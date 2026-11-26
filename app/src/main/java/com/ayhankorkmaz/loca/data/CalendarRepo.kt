package com.ayhankorkmaz.loca.data

import android.Manifest
import android.accounts.Account
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.CalendarContract
import android.provider.ContactsContract
import android.util.Log
import androidx.core.content.ContextCompat
import java.util.Calendar

data class Event(val start: Long, val end: Long, val title: String, val allDay: Boolean)

/** Bugünün kalan etkinlikleri ve yarının etkinlikleri. */
data class Agenda(val today: List<Event>, val tomorrow: List<Event>)

/** Cihazdaki Google hesabıyla senkronlanan takvim. */
object CalendarRepo {
    private const val DAY = 24L * 3600 * 1000
    private var lastSyncRequest = 0L

    private fun granted(ctx: Context, p: String) =
        ContextCompat.checkSelfPermission(ctx, p) == PackageManager.PERMISSION_GRANTED

    private fun startOfDay(now: Long, plusDays: Int): Long = Calendar.getInstance().apply {
        timeInMillis = now
        add(Calendar.DAY_OF_YEAR, plusDays)
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    private fun hasCalendars(ctx: Context): Boolean =
        (ctx.contentResolver.query(CalendarContract.Calendars.CONTENT_URI, arrayOf(CalendarContract.Calendars._ID), null, null, null)
            ?.use { it.count } ?: 0) > 0

    private fun instances(ctx: Context, from: Long, to: Long): List<Event> {
        val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().also {
            ContentUris.appendId(it, from); ContentUris.appendId(it, to)
        }.build()
        return ctx.contentResolver.query(
            uri,
            arrayOf(CalendarContract.Instances.BEGIN, CalendarContract.Instances.END, CalendarContract.Instances.TITLE, CalendarContract.Instances.ALL_DAY),
            null, null, CalendarContract.Instances.BEGIN + " ASC",
        )?.use { c ->
            buildList {
                while (c.moveToNext()) add(Event(c.getLong(0), c.getLong(1), c.getString(2) ?: I18n.s.untitled, c.getInt(3) == 1))
            }
        } ?: emptyList()
    }

    /** null: izin yok ya da cihazda takvim yok. */
    fun agenda(ctx: Context, now: Long): Agenda? {
        if (!granted(ctx, Manifest.permission.READ_CALENDAR)) return null
        return runCatching {
            if (!hasCalendars(ctx)) return null
            val t0 = startOfDay(now, 0); val t1 = startOfDay(now, 1); val t2 = startOfDay(now, 2)
            // Tüm gün etkinlikleri UTC gece yarısıyla saklanır; yerel güne göre ayırmak için başlangıcın tarihine bakıyoruz.
            val all = instances(ctx, t0 - DAY, t2 + DAY)
            fun dayOf(e: Event): Long = if (e.allDay) {
                val utc = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply { timeInMillis = e.start }
                Calendar.getInstance().apply {
                    clear(); set(utc.get(Calendar.YEAR), utc.get(Calendar.MONTH), utc.get(Calendar.DAY_OF_MONTH))
                }.timeInMillis
            } else startOfDay(e.start, 0)
            Agenda(
                today = all.filter { dayOf(it) == t0 && (it.allDay || it.end > now) },
                tomorrow = all.filter { dayOf(it) == t1 },
            )
        }.getOrNull()
    }

    /** Ekran koruyucu için: yarının etkinlikleri. */
    fun tomorrow(ctx: Context): List<Event>? = agenda(ctx, System.currentTimeMillis())?.tomorrow

    /**
     * Android TV takvimi seyrek senkronluyor; ana ekran açıldıkça (en fazla 5 dakikada bir) hızlı senkron iste.
     * Hesap bilgisi takvim tablosundan okunur, ek izin gerekmez.
     */
    fun requestSync(ctx: Context) {
        val now = System.currentTimeMillis()
        if (now - lastSyncRequest < 5 * 60_000) return
        if (!granted(ctx, Manifest.permission.READ_CALENDAR)) return
        lastSyncRequest = now
        runCatching {
            val accounts = ctx.contentResolver.query(
                CalendarContract.Calendars.CONTENT_URI,
                arrayOf(CalendarContract.Calendars.ACCOUNT_NAME, CalendarContract.Calendars.ACCOUNT_TYPE), null, null, null,
            )?.use { c -> buildSet { while (c.moveToNext()) add(Account(c.getString(0), c.getString(1))) } } ?: emptySet()
            accounts.filter { it.type == "com.google" }.forEach { acc ->
                ContentResolver.requestSync(acc, CalendarContract.AUTHORITY, Bundle().apply {
                    putBoolean(ContentResolver.SYNC_EXTRAS_MANUAL, true)
                    putBoolean(ContentResolver.SYNC_EXTRAS_EXPEDITED, true)
                })
            }
        }.onFailure { Log.w("Loca", "takvim senkronu istenemedi", it) }
    }

    /** Cihaz sahibinin adı (Google hesabından gelen profil). */
    fun profileFirstName(ctx: Context): String? {
        if (!granted(ctx, Manifest.permission.READ_CONTACTS)) return null
        return runCatching {
            ctx.contentResolver.query(
                ContactsContract.Profile.CONTENT_URI,
                arrayOf(ContactsContract.Profile.DISPLAY_NAME_PRIMARY), null, null, null,
            )?.use { c -> if (c.moveToFirst()) c.getString(0)?.trim()?.split(" ")?.firstOrNull() else null }
        }.getOrNull()?.ifBlank { null }
    }
}
