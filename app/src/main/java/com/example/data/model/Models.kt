package com.example.data.model

enum class Ders(val key: String, val label: String, val shortLabel: String) {
    ILKYARDIM("ilkyardim", "İlk Yardım", "İlk Yardım"),
    TRAFIK("trafik", "Trafik ve Çevre", "Trafik"),
    MOTOR("motor", "Motor ve Araç Tekniği", "Motor"),
    ADAP("adap", "Trafik Adabı", "Trafik Adabı");

    companion object {
        fun fromKey(key: String): Ders =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: TRAFIK
    }
}

enum class ParcaKategori(val key: String, val label: String) {
    MOTOR("motor", "Motor"),
    FREN("fren", "Fren"),
    SUSPANSIYON("suspansiyon", "Süspansiyon"),
    ELEKTRIK("elektrik", "Elektrik"),
    AYDINLATMA("aydinlatma", "Aydınlatma"),
    KAPORTA("kaporta", "Kaporta"),
    IC("ic", "İç Mekân");

    companion object {
        fun fromKey(key: String): ParcaKategori =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: MOTOR
    }
}

enum class AracTipi(val key: String, val label: String) {
    SEDAN("sedan", "Sedan"),
    HATCHBACK("hatchback", "Hatchback"),
    SUV("suv", "SUV"),
    PICKUP("pickup", "Pickup"),
    DIGER("diger", "Diğer");

    companion object {
        fun fromKey(key: String): AracTipi =
            entries.firstOrNull { it.key.equals(key.trim(), ignoreCase = true) } ?: SEDAN
    }
}

enum class ThemeMode(val key: String, val label: String) {
    LIGHT("light", "Açık"),
    DARK("dark", "Koyu"),
    SYSTEM("system", "Sistem");

    companion object {
        fun fromKey(key: String): ThemeMode =
            entries.firstOrNull { it.key.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

data class Soru(
    val id: String,
    val ders: Ders,
    val metin: String,
    val gorsel: String? = null,
    val siklar: List<String>,
    val dogru: Int,
    val aciklama: String = "",
    val favori: Boolean = false
)

data class Cevap(
    val id: Long = 0,
    val soruId: String,
    val secilen: Int,
    val dogruMu: Boolean,
    val tarih: Long
)

data class DersSkor(
    val dogru: Int,
    val yanlis: Int,
    val bos: Int,
    val toplam: Int
)

data class SinavSoruDetay(
    val soruId: String,
    val soruMetni: String,
    val ders: Ders,
    val siklar: List<String>,
    val secilen: Int?,
    val dogru: Int,
    val aciklama: String
)

data class SinavSonucu(
    val id: String,
    val tarih: Long,
    val puan: Int,
    val dogru: Int,
    val yanlis: Int,
    val bos: Int,
    val dersDagilimi: Map<Ders, DersSkor>,
    val sureSn: Int,
    val detaylar: List<SinavSoruDetay> = emptyList()
)

data class HingeConfig(
    val axis: String = "x",
    val maxAngleDeg: Float = 55f,
    val pivotHint: String = "auto"
)

data class AracModeli(
    val id: String,
    val ad: String,
    val tip: AracTipi,
    val dosyaYolu: String,
    val dosyaBoyutu: Long = 0L,
    val parcaEslesmeleri: Map<String, String> = emptyMap(),
    val menteseAyarlari: Map<String, HingeConfig> = emptyMap()
) {
    val isProceduralDefault: Boolean
        get() = dosyaYolu == PROCEDURAL_MODEL_PATH

    companion object {
        const val PROCEDURAL_MODEL_PATH = "procedural://default_sedan"
    }
}

data class Parca(
    val id: String,
    val ad: String,
    val kategori: ParcaKategori,
    val aciklama: String,
    val sinavNotu: String
)

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val vibrationEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val examDurationMin: Int = 45,
    val examQuestionCount: Int = 50
)

data class BulkImportResult(
    val addedCount: Int,
    val skippedDuplicates: Int,
    val errors: List<String>
)
