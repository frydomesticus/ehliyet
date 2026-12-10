package com.example.utils

import com.example.data.model.Cevap
import com.example.data.model.Ders
import com.example.data.model.DersSkor
import com.example.data.model.SinavSonucu
import com.example.data.model.SinavSoruDetay
import com.example.data.model.Soru
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.roundToInt

object DateAndScoringUtils {

    private val trLocale = Locale("tr", "TR")

    fun formatTodayTurkish(): String {
        val fmt = SimpleDateFormat("d MMMM yyyy, EEEE", trLocale)
        return fmt.format(Date())
    }

    fun formatShortDateTime(epochMillis: Long): String {
        val fmt = SimpleDateFormat("d MMM yyyy • HH:mm", trLocale)
        return fmt.format(Date(epochMillis))
    }

    fun formatCountdown(seconds: Int): String {
        val clamped = seconds.coerceAtLeast(0)
        val m = clamped / 60
        val s = clamped % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    data class StreakInfo(
        val currentStreakDays: Int,
        val weekDaysActive: List<Boolean> // Mon..Sun (7 elements)
    )

    fun computeStreak(cevaplar: List<Cevap>, sinavlar: List<SinavSonucu>): StreakInfo {
        val activeDayKeys = mutableSetOf<Int>()
        val cal = Calendar.getInstance()

        fun addDay(ts: Long) {
            cal.timeInMillis = ts
            activeDayKeys.add(cal.get(Calendar.YEAR) * 1000 + cal.get(Calendar.DAY_OF_YEAR))
        }

        cevaplar.forEach { addDay(it.tarih) }
        sinavlar.forEach { addDay(it.tarih) }

        // Compute consecutive streak ending today (or yesterday if today hasn't been studied yet)
        val probe = Calendar.getInstance()
        fun dayKey(c: Calendar) = c.get(Calendar.YEAR) * 1000 + c.get(Calendar.DAY_OF_YEAR)

        var streak = 0
        if (dayKey(probe) !in activeDayKeys) {
            probe.add(Calendar.DAY_OF_YEAR, -1)
        }
        while (dayKey(probe) in activeDayKeys) {
            streak++
            probe.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Compute current week Mon..Sun indicators
        val weekCal = Calendar.getInstance()
        weekCal.firstDayOfWeek = Calendar.MONDAY
        val dow = weekCal.get(Calendar.DAY_OF_WEEK)
        val offsetFromMonday = if (dow == Calendar.SUNDAY) 6 else dow - Calendar.MONDAY
        weekCal.add(Calendar.DAY_OF_YEAR, -offsetFromMonday)

        val weekFlags = (0 until 7).map { idx ->
            val day = weekCal.clone() as Calendar
            day.add(Calendar.DAY_OF_YEAR, idx)
            dayKey(day) in activeDayKeys
        }

        return StreakInfo(currentStreakDays = streak, weekDaysActive = weekFlags)
    }

    data class GeneratedExam(
        val questions: List<Soru>,
        val shortfallNotice: String?
    )

    /**
     * Generates a realistic B-class e-exam with official proportions:
     * İlk Yardım 12 (24%), Trafik 23 (46%), Motor 9 (18%), Trafik Adabı 6 (12%) for 50 questions.
     * Scales proportionally for custom counts; fills shortfalls from remaining subjects and reports notice.
     */
    fun generateExam(allQuestions: List<Soru>, requestedTotal: Int): GeneratedExam {
        if (allQuestions.isEmpty()) {
            return GeneratedExam(emptyList(), "Soru bankasında hiç soru bulunmuyor.")
        }

        val targetTotal = requestedTotal.coerceAtMost(allQuestions.size)
        val weights = mapOf(
            Ders.ILKYARDIM to 12,
            Ders.TRAFIK to 23,
            Ders.MOTOR to 9,
            Ders.ADAP to 6
        )

        val quotas = mutableMapOf<Ders, Int>()
        var assigned = 0
        val order = listOf(Ders.ILKYARDIM, Ders.TRAFIK, Ders.MOTOR, Ders.ADAP)
        for (ders in order) {
            val q = ((weights[ders] ?: 0) * targetTotal) / 50
            quotas[ders] = q
            assigned += q
        }
        var remainder = targetTotal - assigned
        var idx = 0
        while (remainder > 0) {
            val ders = order[idx % order.size]
            quotas[ders] = (quotas[ders] ?: 0) + 1
            remainder--
            idx++
        }

        val bySubject = allQuestions.groupBy { it.ders }.mapValues { it.value.shuffled().toMutableList() }
        val picked = mutableListOf<Soru>()
        val shortfallSubjects = mutableListOf<String>()

        for (ders in order) {
            val need = quotas[ders] ?: 0
            val pool = bySubject[ders] ?: mutableListOf()
            val takeCount = need.coerceAtMost(pool.size)
            repeat(takeCount) { picked.add(pool.removeAt(0)) }
            if (takeCount < need) {
                shortfallSubjects.add("${ders.shortLabel} ($takeCount/$need)")
            }
        }

        // Fill remaining slots from leftover questions across all subjects
        if (picked.size < targetTotal) {
            val leftovers = bySubject.values.flatten().shuffled()
            for (q in leftovers) {
                if (picked.size >= targetTotal) break
                picked.add(q)
            }
        }

        val notices = mutableListOf<String>()
        if (shortfallSubjects.isNotEmpty()) {
            notices.add("Bazı derslerde soru sayısı az olduğu için eksik kısım diğer derslerden tamamlandı: ${shortfallSubjects.joinToString(", ")}.")
        }
        if (allQuestions.size < requestedTotal) {
            notices.add("Soru bankasında toplam ${allQuestions.size} soru bulunduğu için sınav ${picked.size} soru ile başlatıldı.")
        }

        return GeneratedExam(
            questions = picked,
            shortfallNotice = notices.takeIf { it.isNotEmpty() }?.joinToString(" ")
        )
    }

    fun evaluateExam(
        questions: List<Soru>,
        answers: Map<String, Int>,
        elapsedSeconds: Int
    ): SinavSonucu {
        var dogru = 0
        var yanlis = 0
        var bos = 0
        val dersCounts = Ders.entries.associateWith { intArrayOf(0, 0, 0, 0) } // d, y, b, t
        val details = mutableListOf<SinavSoruDetay>()

        for (q in questions) {
            val selected = answers[q.id]
            val arr = dersCounts[q.ders]!!
            arr[3]++
            when {
                selected == null -> {
                    bos++
                    arr[2]++
                }
                selected == q.dogru -> {
                    dogru++
                    arr[0]++
                }
                else -> {
                    yanlis++
                    arr[1]++
                }
            }
            details.add(
                SinavSoruDetay(
                    soruId = q.id,
                    soruMetni = q.metin,
                    ders = q.ders,
                    siklar = q.siklar,
                    secilen = selected,
                    dogru = q.dogru,
                    aciklama = q.aciklama
                )
            )
        }

        val total = questions.size.coerceAtLeast(1)
        val puan = if (total == 50) dogru * 2 else ((dogru.toDouble() / total.toDouble()) * 100.0).roundToInt()

        val dersDagilimi = dersCounts.mapValues { (_, arr) ->
            DersSkor(dogru = arr[0], yanlis = arr[1], bos = arr[2], toplam = arr[3])
        }

        return SinavSonucu(
            id = "exam_${UUID.randomUUID().toString().take(8)}",
            tarih = System.currentTimeMillis(),
            puan = puan.coerceIn(0, 100),
            dogru = dogru,
            yanlis = yanlis,
            bos = bos,
            dersDagilimi = dersDagilimi,
            sureSn = elapsedSeconds,
            detaylar = details
        )
    }
}
