package com.ayhankorkmaz.loca.data

import java.util.Calendar

/** Emülatörde ekran görüntüsü için örnek veriler (yalnız debug derlemesinde, "demo" ile açılınca). */
object Demo {
    fun apps(): List<TvApp> = listOf("netflix", "youtube", "tod", "hbo", "prime", "kids", "disney", "spotify").map { k ->
        val b = AppsRepo.brandFor(k)
        TvApp("demo.$k", b.short ?: k, null, b)
    }

    fun agenda() = Agenda(emptyList(), events())

    fun events(): List<Event> {
        fun at(h: Int, m: Int) = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, h); set(Calendar.MINUTE, m); set(Calendar.SECOND, 0)
        }.timeInMillis
        return listOf(
            Event(at(8, 30), at(8, 30) + 3_600_000, if (tr) "Proje durum toplantısı" else "Project status meeting", false),
            Event(at(11, 0), at(11, 0) + 3_600_000, if (tr) "Tedarikçi görüşmesi" else "Supplier call", false),
            Event(at(15, 30), at(15, 30) + 3_600_000, if (tr) "Haftalık değerlendirme" else "Weekly review", false),
        )
    }

    fun message() = if (tr) PanoMessage("Yemek hazır, sofraya!", "Mutfak", System.currentTimeMillis() - 60_000)
    else PanoMessage("Dinner's ready, come to the table!", "Kitchen", System.currentTimeMillis() - 60_000)

    private val tr get() = I18n.s.code == "tr"

    fun usage() = Usage(mapOf("demo.netflix" to 190L), "demo.netflix")
}
