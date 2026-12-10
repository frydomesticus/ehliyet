package com.example.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.catalog.DefaultParts
import com.example.data.catalog.SampleQuestions
import com.example.data.local.AppDatabase
import com.example.data.local.AracModeliEntity
import com.example.data.local.CevapEntity
import com.example.data.local.SinavSonucuEntity
import com.example.data.local.SoruEntity
import com.example.data.model.AracModeli
import com.example.data.model.AracTipi
import com.example.data.model.BulkImportResult
import com.example.data.model.Cevap
import com.example.data.model.Ders
import com.example.data.model.HingeConfig
import com.example.data.model.SinavSonucu
import com.example.data.model.Soru
import com.example.utils.JsonCodecs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class EhliyetimRepository(
    private val context: Context,
    private val db: AppDatabase
) {
    private val soruDao = db.soruDao()
    private val cevapDao = db.cevapDao()
    private val sinavDao = db.sinavSonucuDao()
    private val modelDao = db.aracModeliDao()

    val sorularFlow: Flow<List<Soru>> = soruDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val cevaplarFlow: Flow<List<Cevap>> = cevapDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val sinavSonuclariFlow: Flow<List<SinavSonucu>> = sinavDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    val aracModelleriFlow: Flow<List<AracModeli>> = modelDao.observeAll().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (soruDao.count() == 0) {
            soruDao.insertAll(SampleQuestions.initialQuestions.map { it.toEntity() })
        }
        if (modelDao.count() == 0) {
            val defaultCar = AracModeli(
                id = DEFAULT_PROCEDURAL_MODEL_ID,
                ad = "Ehliyetim Sedan (Dahili)",
                tip = AracTipi.SEDAN,
                dosyaYolu = AracModeli.PROCEDURAL_MODEL_PATH,
                dosyaBoyutu = 0L,
                parcaEslesmeleri = DefaultParts.defaultProceduralMappings,
                menteseAyarlari = DefaultParts.defaultProceduralHinges
            )
            modelDao.upsert(defaultCar.toEntity())
        }
    }

    suspend fun upsertSoru(soru: Soru) = withContext(Dispatchers.IO) {
        soruDao.upsert(soru.toEntity())
    }

    suspend fun toggleFavori(soruId: String, favori: Boolean) = withContext(Dispatchers.IO) {
        soruDao.updateFavori(soruId, favori)
    }

    suspend fun deleteSoru(soruId: String) = withContext(Dispatchers.IO) {
        soruDao.deleteById(soruId)
    }

    suspend fun recordCevap(soruId: String, secilen: Int, dogruMu: Boolean) = withContext(Dispatchers.IO) {
        cevapDao.insert(
            CevapEntity(
                soruId = soruId,
                secilen = secilen,
                dogruMu = dogruMu,
                tarih = System.currentTimeMillis()
            )
        )
    }

    suspend fun saveSinavSonucu(sonuc: SinavSonucu) = withContext(Dispatchers.IO) {
        sinavDao.insert(sonuc.toEntity())
    }

    suspend fun bulkImportQuestions(rawJson: String): BulkImportResult = withContext(Dispatchers.IO) {
        val existing = soruDao.getAllOnce()
            .map { it.metin.trim().lowercase().replace(Regex("\\s+"), " ") }
            .toSet()
        val (valid, skipped, errors) = JsonCodecs.parseBulkQuestions(rawJson, existing)
        if (valid.isNotEmpty()) {
            soruDao.insertAll(valid.map { it.toEntity() })
        }
        BulkImportResult(
            addedCount = valid.size,
            skippedDuplicates = skipped,
            errors = errors
        )
    }

    fun getModelsDir(): File {
        val dir = File(context.filesDir, "models")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun importGlbModel(
        sourceUri: Uri,
        name: String,
        tip: AracTipi,
        onProgress: (Float) -> Unit
    ): Result<AracModeli> = withContext(Dispatchers.IO) {
        runCatching {
            val resolver = context.contentResolver
            var totalBytes = -1L
            var originalName = "model.glb"
            resolver.query(sourceUri, null, null, null, null)?.use { cursor ->
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (cursor.moveToFirst()) {
                    if (sizeIdx >= 0) totalBytes = cursor.getLong(sizeIdx)
                    if (nameIdx >= 0) originalName = cursor.getString(nameIdx) ?: "model.glb"
                }
            }

            val ext = if (originalName.lowercase().endsWith(".gltf")) "gltf" else "glb"
            val id = "model_${UUID.randomUUID().toString().take(8)}"
            val destFile = File(getModelsDir(), "$id.$ext")

            resolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    val buffer = ByteArray(64 * 1024)
                    var copied = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read <= 0) break
                        output.write(buffer, 0, read)
                        copied += read
                        if (totalBytes > 0L) {
                            onProgress((copied.toFloat() / totalBytes.toFloat()).coerceIn(0f, 1f))
                        }
                    }
                    totalBytes = copied
                }
            } ?: error("Model dosyası okunamadı.")

            onProgress(1f)
            val entity = AracModeli(
                id = id,
                ad = name.trim().ifBlank { originalName.substringBeforeLast('.') },
                tip = tip,
                dosyaYolu = destFile.name,
                dosyaBoyutu = totalBytes,
                parcaEslesmeleri = emptyMap(),
                menteseAyarlari = emptyMap()
            )
            modelDao.upsert(entity.toEntity())
            entity
        }
    }

    suspend fun updateModelPartMapping(model: AracModeli, meshName: String, partId: String?) =
        withContext(Dispatchers.IO) {
            val next = model.parcaEslesmeleri.toMutableMap()
            if (partId == null) next.remove(meshName) else next[meshName] = partId
            modelDao.upsert(model.copy(parcaEslesmeleri = next).toEntity())
        }

    suspend fun updateModelHinge(model: AracModeli, meshName: String, config: HingeConfig?) =
        withContext(Dispatchers.IO) {
            val next = model.menteseAyarlari.toMutableMap()
            if (config == null) next.remove(meshName) else next[meshName] = config
            modelDao.upsert(model.copy(menteseAyarlari = next).toEntity())
        }

    suspend fun deleteModel(model: AracModeli) = withContext(Dispatchers.IO) {
        if (model.isProceduralDefault) return@withContext
        val file = File(getModelsDir(), model.dosyaYolu)
        if (file.exists()) file.delete()
        modelDao.deleteById(model.id)
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val sorular = soruDao.getAllOnce().map { it.toDomain() }
        val cevaplar = cevapDao.getAllOnce().map { it.toDomain() }
        val sinavlar = sinavDao.getAllOnce().map { it.toDomain() }
        val modeller = modelDao.getAllOnce().map { it.toDomain() }
        JsonCodecs.exportFullBackupJson(sorular, cevaplar, sinavlar, modeller)
    }

    suspend fun restoreBackupJson(rawJson: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val root = JSONObject(rawJson)
            val sorularArr = root.optJSONArray("sorular")
                ?: error("Geçersiz yedek dosyası: 'sorular' alanı bulunamadı.")

            val parsedSorular = mutableListOf<SoruEntity>()
            for (i in 0 until sorularArr.length()) {
                val obj = sorularArr.optJSONObject(i) ?: continue
                val sikArr = obj.optJSONArray("siklar") ?: continue
                if (sikArr.length() != 4) continue
                parsedSorular.add(
                    SoruEntity(
                        id = obj.optString("id", "q_${UUID.randomUUID().toString().take(8)}"),
                        ders = Ders.fromKey(obj.optString("ders", "trafik")).key,
                        metin = obj.optString("metin", ""),
                        gorsel = if (obj.isNull("gorsel")) null else obj.optString("gorsel").ifBlank { null },
                        sikA = sikArr.optString(0, ""),
                        sikB = sikArr.optString(1, ""),
                        sikC = sikArr.optString(2, ""),
                        sikD = sikArr.optString(3, ""),
                        dogru = obj.optInt("dogru", 0).coerceIn(0, 3),
                        aciklama = obj.optString("aciklama", ""),
                        favori = obj.optBoolean("favori", false)
                    )
                )
            }

            if (parsedSorular.isNotEmpty()) {
                soruDao.deleteAll()
                soruDao.insertAll(parsedSorular)
            }

            val cevaplarArr = root.optJSONArray("cevaplar")
            if (cevaplarArr != null) {
                cevapDao.deleteAll()
                val items = (0 until cevaplarArr.length()).mapNotNull { idx ->
                    val o = cevaplarArr.optJSONObject(idx) ?: return@mapNotNull null
                    CevapEntity(
                        soruId = o.optString("soruId", ""),
                        secilen = o.optInt("secilen", 0),
                        dogruMu = o.optBoolean("dogruMu", false),
                        tarih = o.optLong("tarih", System.currentTimeMillis())
                    )
                }
                if (items.isNotEmpty()) cevapDao.insertAll(items)
            }

            val sinavlarArr = root.optJSONArray("sinavlar")
            if (sinavlarArr != null) {
                sinavDao.deleteAll()
                val items = (0 until sinavlarArr.length()).mapNotNull { idx ->
                    val o = sinavlarArr.optJSONObject(idx) ?: return@mapNotNull null
                    SinavSonucuEntity(
                        id = o.optString("id", UUID.randomUUID().toString()),
                        tarih = o.optLong("tarih", System.currentTimeMillis()),
                        puan = o.optInt("puan", 0),
                        dogru = o.optInt("dogru", 0),
                        yanlis = o.optInt("yanlis", 0),
                        bos = o.optInt("bos", 0),
                        dersDagilimiJson = o.optString("dersDagilimiJson", "{}"),
                        sureSn = o.optInt("sureSn", 0),
                        detaylarJson = o.optString("detaylarJson", "[]")
                    )
                }
                if (items.isNotEmpty()) sinavDao.insertAll(items)
            }

            // Restore 3D part & hinge mappings for matching models on device
            val eslesmelerObj = root.optJSONObject("parcaEslesmeleri")
            val menteselerObj = root.optJSONObject("menteseAyarlari")
            if (eslesmelerObj != null || menteselerObj != null) {
                val existingModels = modelDao.getAllOnce()
                for (m in existingModels) {
                    val newMappingsJson = eslesmelerObj?.optJSONObject(m.id)?.toString()
                        ?: m.parcaEslesmeleriJson
                    val newHingesJson = menteselerObj?.optJSONObject(m.id)?.toString()
                        ?: m.menteseAyarlariJson
                    modelDao.upsert(
                        m.copy(
                            parcaEslesmeleriJson = newMappingsJson,
                            menteseAyarlariJson = newHingesJson
                        )
                    )
                }
            }

            "${parsedSorular.size} soru ve tüm çalışma geçmişi başarıyla geri yüklendi."
        }
    }

    suspend fun resetProgress() = withContext(Dispatchers.IO) {
        cevapDao.deleteAll()
        sinavDao.deleteAll()
    }

    companion object {
        const val DEFAULT_PROCEDURAL_MODEL_ID = "default_procedural_sedan"
    }
}

private fun SoruEntity.toDomain() = Soru(
    id = id,
    ders = Ders.fromKey(ders),
    metin = metin,
    gorsel = gorsel,
    siklar = listOf(sikA, sikB, sikC, sikD),
    dogru = dogru,
    aciklama = aciklama,
    favori = favori
)

private fun Soru.toEntity() = SoruEntity(
    id = id,
    ders = ders.key,
    metin = metin,
    gorsel = gorsel,
    sikA = siklar.getOrElse(0) { "" },
    sikB = siklar.getOrElse(1) { "" },
    sikC = siklar.getOrElse(2) { "" },
    sikD = siklar.getOrElse(3) { "" },
    dogru = dogru.coerceIn(0, 3),
    aciklama = aciklama,
    favori = favori
)

private fun CevapEntity.toDomain() = Cevap(
    id = id,
    soruId = soruId,
    secilen = secilen,
    dogruMu = dogruMu,
    tarih = tarih
)

private fun SinavSonucuEntity.toDomain() = SinavSonucu(
    id = id,
    tarih = tarih,
    puan = puan,
    dogru = dogru,
    yanlis = yanlis,
    bos = bos,
    dersDagilimi = JsonCodecs.decodeDersDagilimi(dersDagilimiJson),
    sureSn = sureSn,
    detaylar = JsonCodecs.decodeSinavDetaylar(detaylarJson)
)

private fun SinavSonucu.toEntity() = SinavSonucuEntity(
    id = id,
    tarih = tarih,
    puan = puan,
    dogru = dogru,
    yanlis = yanlis,
    bos = bos,
    dersDagilimiJson = JsonCodecs.encodeDersDagilimi(dersDagilimi),
    sureSn = sureSn,
    detaylarJson = JsonCodecs.encodeSinavDetaylar(detaylar)
)

private fun AracModeliEntity.toDomain() = AracModeli(
    id = id,
    ad = ad,
    tip = AracTipi.fromKey(tip),
    dosyaYolu = dosyaYolu,
    dosyaBoyutu = dosyaBoyutu,
    parcaEslesmeleri = JsonCodecs.decodeStringMap(parcaEslesmeleriJson),
    menteseAyarlari = JsonCodecs.decodeHingeMap(menteseAyarlariJson)
)

private fun AracModeli.toEntity() = AracModeliEntity(
    id = id,
    ad = ad,
    tip = tip.key,
    dosyaYolu = dosyaYolu,
    dosyaBoyutu = dosyaBoyutu,
    parcaEslesmeleriJson = JsonCodecs.encodeStringMap(parcaEslesmeleri),
    menteseAyarlariJson = JsonCodecs.encodeHingeMap(menteseAyarlari)
)
