package com.example.utils

import com.example.data.model.AracModeli
import com.example.data.model.Cevap
import com.example.data.model.Ders
import com.example.data.model.DersSkor
import com.example.data.model.HingeConfig
import com.example.data.model.SinavSonucu
import com.example.data.model.SinavSoruDetay
import com.example.data.model.Soru
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

object JsonCodecs {

    val sampleBulkImportJson: String = """
[
  {
    "ders": "motor",
    "metin": "Motor soğutma sisteminde radyatör suyu eksildiğinde aşağıdakilerden hangisi meydana gelir?",
    "siklar": [
      "Motor hararet yapar",
      "Yakıt tüketimi düşer",
      "Akü daha hızlı şarj olur",
      "Fren mesafesi kısalır"
    ],
    "dogru": 0,
    "aciklama": "Radyatör suyu eksildiğinde motor yeterince soğutulamaz ve hararet yükselir."
  },
  {
    "ders": "trafik",
    "metin": "Yerleşim yerleri içinde otomobiller için aksi belirtilmedikçe azami hız sınırı kaç km/saattir?",
    "siklar": ["30", "50", "70", "90"],
    "dogru": 1,
    "aciklama": "Yerleşim yerleri içinde otomobiller için genel hız sınırı 50 km/saattir."
  }
]
    """.trimIndent()

    fun encodeDersDagilimi(map: Map<Ders, DersSkor>): String {
        val obj = JSONObject()
        map.forEach { (ders, skor) ->
            obj.put(
                ders.key,
                JSONObject().apply {
                    put("dogru", skor.dogru)
                    put("yanlis", skor.yanlis)
                    put("bos", skor.bos)
                    put("toplam", skor.toplam)
                }
            )
        }
        return obj.toString()
    }

    fun decodeDersDagilimi(json: String): Map<Ders, DersSkor> {
        if (json.isBlank()) return emptyMap()
        val result = mutableMapOf<Ders, DersSkor>()
        runCatching {
            val obj = JSONObject(json)
            for (ders in Ders.entries) {
                val item = obj.optJSONObject(ders.key) ?: continue
                result[ders] = DersSkor(
                    dogru = item.optInt("dogru", 0),
                    yanlis = item.optInt("yanlis", 0),
                    bos = item.optInt("bos", 0),
                    toplam = item.optInt("toplam", 0)
                )
            }
        }
        return result
    }

    fun encodeSinavDetaylar(list: List<SinavSoruDetay>): String {
        val arr = JSONArray()
        list.forEach { d ->
            arr.put(
                JSONObject().apply {
                    put("soruId", d.soruId)
                    put("soruMetni", d.soruMetni)
                    put("ders", d.ders.key)
                    put("siklar", JSONArray(d.siklar))
                    if (d.secilen != null) put("secilen", d.secilen) else put("secilen", JSONObject.NULL)
                    put("dogru", d.dogru)
                    put("aciklama", d.aciklama)
                }
            )
        }
        return arr.toString()
    }

    fun decodeSinavDetaylar(json: String): List<SinavSoruDetay> {
        if (json.isBlank()) return emptyList()
        val out = mutableListOf<SinavSoruDetay>()
        runCatching {
            val arr = JSONArray(json)
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val sikArr = obj.optJSONArray("siklar") ?: JSONArray()
                val siklar = (0 until sikArr.length()).map { sikArr.optString(it, "") }
                val secilen = if (obj.isNull("secilen")) null else obj.optInt("secilen")
                out.add(
                    SinavSoruDetay(
                        soruId = obj.optString("soruId", ""),
                        soruMetni = obj.optString("soruMetni", ""),
                        ders = Ders.fromKey(obj.optString("ders", "trafik")),
                        siklar = siklar,
                        secilen = secilen,
                        dogru = obj.optInt("dogru", 0),
                        aciklama = obj.optString("aciklama", "")
                    )
                )
            }
        }
        return out
    }

    fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun decodeStringMap(json: String): Map<String, String> {
        if (json.isBlank()) return emptyMap()
        val out = mutableMapOf<String, String>()
        runCatching {
            val obj = JSONObject(json)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val value = obj.optString(key, "")
                if (value.isNotBlank()) out[key] = value
            }
        }
        return out
    }

    fun encodeHingeMap(map: Map<String, HingeConfig>): String {
        val obj = JSONObject()
        map.forEach { (meshName, cfg) ->
            obj.put(
                meshName,
                JSONObject().apply {
                    put("axis", cfg.axis)
                    put("maxAngleDeg", cfg.maxAngleDeg.toDouble())
                    put("pivotHint", cfg.pivotHint)
                }
            )
        }
        return obj.toString()
    }

    fun decodeHingeMap(json: String): Map<String, HingeConfig> {
        if (json.isBlank()) return emptyMap()
        val out = mutableMapOf<String, HingeConfig>()
        runCatching {
            val obj = JSONObject(json)
            val keys = obj.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                val item = obj.optJSONObject(key) ?: continue
                out[key] = HingeConfig(
                    axis = item.optString("axis", "x"),
                    maxAngleDeg = item.optDouble("maxAngleDeg", 55.0).toFloat(),
                    pivotHint = item.optString("pivotHint", "auto")
                )
            }
        }
        return out
    }

    /**
     * Parses a JSON array of questions and reports line/index-level validation errors.
     */
    fun parseBulkQuestions(
        rawJson: String,
        existingTextsNormalized: Set<String>
    ): Triple<List<Soru>, Int, List<String>> {
        val valid = mutableListOf<Soru>()
        val errors = mutableListOf<String>()
        var skippedDuplicates = 0
        val seenInBatch = existingTextsNormalized.toMutableSet()

        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) {
            return Triple(emptyList(), 0, listOf("Satır 1: JSON içeriği boş."))
        }

        val jsonArray = try {
            JSONArray(trimmed)
        } catch (e: Exception) {
            val lineNum = extractLineNumber(trimmed, e.message)
            return Triple(
                emptyList(),
                0,
                listOf("Satır $lineNum: Geçersiz JSON dizisi formatı (${e.message ?: "sözdizimi hatası"}). Dizi '[ ... ]' ile başlamalıdır.")
            )
        }

        // Approximate line numbers for each item in rawJson for precise user feedback
        val objectStartLines = findTopLevelObjectLines(trimmed)

        for (i in 0 until jsonArray.length()) {
            val lineHint = objectStartLines.getOrNull(i) ?: (i + 1)
            val obj = jsonArray.optJSONObject(i)
            if (obj == null) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): Nesne (JSON object) bekleniyordu.")
                continue
            }

            val dersKey = obj.optString("ders", "").trim().lowercase()
            val validDersKeys = setOf("ilkyardim", "trafik", "motor", "adap")
            if (dersKey !in validDersKeys) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): 'ders' alanı ilkyardim, trafik, motor veya adap olmalıdır.")
                continue
            }

            val metin = obj.optString("metin", "").trim()
            if (metin.length < 5) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): 'metin' en az 5 karakter olmalıdır.")
                continue
            }

            val siklarArr = obj.optJSONArray("siklar")
            if (siklarArr == null || siklarArr.length() != 4) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): 'siklar' tam olarak 4 seçenek içeren bir dizi olmalıdır.")
                continue
            }
            val siklar = (0 until 4).map { siklarArr.optString(it, "").trim() }
            if (siklar.any { it.isEmpty() }) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): Şıklardan hiçbiri boş bırakılamaz.")
                continue
            }

            if (!obj.has("dogru")) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): 'dogru' (0, 1, 2 veya 3) alanı zorunludur.")
                continue
            }
            val dogru = obj.optInt("dogru", -1)
            if (dogru !in 0..3) {
                errors.add("Kayıt #${i + 1} (Satır $lineHint): 'dogru' değeri 0 ile 3 arasında olmalıdır.")
                continue
            }

            val normalized = metin.lowercase().replace(Regex("\\s+"), " ")
            if (normalized in seenInBatch) {
                skippedDuplicates++
                continue
            }
            seenInBatch.add(normalized)

            val gorsel = if (obj.isNull("gorsel")) null else obj.optString("gorsel", "").ifBlank { null }
            val aciklama = obj.optString("aciklama", "").trim()
            val favori = obj.optBoolean("favori", false)
            val id = obj.optString("id", "").ifBlank { "q_${UUID.randomUUID().toString().take(8)}" }

            valid.add(
                Soru(
                    id = id,
                    ders = Ders.fromKey(dersKey),
                    metin = metin,
                    gorsel = gorsel,
                    siklar = siklar,
                    dogru = dogru,
                    aciklama = aciklama,
                    favori = favori
                )
            )
        }

        return Triple(valid, skippedDuplicates, errors)
    }

    private fun extractLineNumber(text: String, message: String?): Int {
        val match = Regex("character (\\d+)").find(message ?: "")
        val charIdx = match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: return 1
        return text.take(charIdx.coerceAtMost(text.length)).count { it == '\n' } + 1
    }

    private fun findTopLevelObjectLines(text: String): List<Int> {
        val lines = mutableListOf<Int>()
        var depth = 0
        var inString = false
        var escaped = false
        var currentLine = 1
        for (ch in text) {
            if (ch == '\n') currentLine++
            if (escaped) {
                escaped = false
                continue
            }
            if (ch == '\\' && inString) {
                escaped = true
                continue
            }
            if (ch == '"') {
                inString = !inString
                continue
            }
            if (!inString) {
                if (ch == '{') {
                    if (depth == 0) lines.add(currentLine)
                    depth++
                } else if (ch == '}') {
                    depth = (depth - 1).coerceAtLeast(0)
                }
            }
        }
        return lines
    }

    fun exportFullBackupJson(
        sorular: List<Soru>,
        cevaplar: List<Cevap>,
        sinavlar: List<SinavSonucu>,
        modeller: List<AracModeli>
    ): String {
        val root = JSONObject()
        root.put("version", 1)
        root.put("app", "Ehliyetim")
        root.put("exportedAt", System.currentTimeMillis())
        root.put("note", "3D model binary dosyalari haric tum uygulama verilerini icerir.")

        val sorularArr = JSONArray()
        sorular.forEach { s ->
            sorularArr.put(
                JSONObject().apply {
                    put("id", s.id)
                    put("ders", s.ders.key)
                    put("metin", s.metin)
                    if (s.gorsel != null) put("gorsel", s.gorsel)
                    put("siklar", JSONArray(s.siklar))
                    put("dogru", s.dogru)
                    put("aciklama", s.aciklama)
                    put("favori", s.favori)
                }
            )
        }
        root.put("sorular", sorularArr)

        val cevaplarArr = JSONArray()
        cevaplar.forEach { c ->
            cevaplarArr.put(
                JSONObject().apply {
                    put("soruId", c.soruId)
                    put("secilen", c.secilen)
                    put("dogruMu", c.dogruMu)
                    put("tarih", c.tarih)
                }
            )
        }
        root.put("cevaplar", cevaplarArr)

        val sinavlarArr = JSONArray()
        sinavlar.forEach { e ->
            sinavlarArr.put(
                JSONObject().apply {
                    put("id", e.id)
                    put("tarih", e.tarih)
                    put("puan", e.puan)
                    put("dogru", e.dogru)
                    put("yanlis", e.yanlis)
                    put("bos", e.bos)
                    put("dersDagilimiJson", encodeDersDagilimi(e.dersDagilimi))
                    put("sureSn", e.sureSn)
                    put("detaylarJson", encodeSinavDetaylar(e.detaylar))
                }
            )
        }
        root.put("sinavlar", sinavlarArr)

        val eslesmelerObj = JSONObject()
        val menteselerObj = JSONObject()
        modeller.forEach { m ->
            eslesmelerObj.put(m.id, JSONObject(encodeStringMap(m.parcaEslesmeleri)))
            menteselerObj.put(m.id, JSONObject(encodeHingeMap(m.menteseAyarlari)))
        }
        root.put("parcaEslesmeleri", eslesmelerObj)
        root.put("menteseAyarlari", menteselerObj)

        return root.toString(2)
    }
}
