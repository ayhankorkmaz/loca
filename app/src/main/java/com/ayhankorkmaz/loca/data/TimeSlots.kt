package com.ayhankorkmaz.loca.data

import java.util.Calendar

/** Haftanın günü + günün dilimi (sabah, öğlen, akşam, gece). */
object TimeSlots {
    fun slotOfHour(h: Int): Int = when (h) {
        in 5..11 -> 0
        in 12..17 -> 1
        in 18..23 -> 2
        else -> 3
    }

    fun bucket(millis: Long): Int {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return c.get(Calendar.DAY_OF_WEEK) * 10 + slotOfHour(c.get(Calendar.HOUR_OF_DAY))
    }

    /** "Salı akşamı", "Tuesday evening" ... */
    fun label(millis: Long): String {
        val c = Calendar.getInstance().apply { timeInMillis = millis }
        return I18n.s.slotLabel(c.get(Calendar.DAY_OF_WEEK), slotOfHour(c.get(Calendar.HOUR_OF_DAY)))
    }

    fun greeting(millis: Long): String =
        I18n.s.greeting(Calendar.getInstance().apply { timeInMillis = millis }.get(Calendar.HOUR_OF_DAY))
}
