package com.ayhankorkmaz.loca.data

import android.app.AppOpsManager
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.os.Build
import android.os.Process
import java.util.Calendar

/** weekMinutes: bu haftanın izleme süresi; totals: son 4 haftanın puanı (dakika ya da izin yoksa açılış sayısı). */
data class Usage(val weekMinutes: Map<String, Long>, val favoriteNow: String?, val totals: Map<String, Long> = emptyMap())

/** Haftalık izleme süresi ve "bu saatte genelde açtığın" uygulama. */
object UsageRepo {
    fun hasAccess(ctx: Context): Boolean {
        val aom = ctx.getSystemService(AppOpsManager::class.java)
        val mode = if (Build.VERSION.SDK_INT >= 29) {
            aom.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        } else {
            @Suppress("DEPRECATION")
            aom.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        }
        return mode == AppOpsManager.MODE_ALLOWED
    }

    fun load(ctx: Context, now: Long): Usage {
        val bucket = TimeSlots.bucket(now)
        val launches = Store.launchTotals().mapValues { it.value.toLong() }
        if (!hasAccess(ctx)) return Usage(emptyMap(), Store.favoriteFromLaunches(bucket), launches)
        val usm = ctx.getSystemService(UsageStatsManager::class.java)

        val weekStart = Calendar.getInstance().apply {
            firstDayOfWeek = Calendar.MONDAY
            set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (timeInMillis > now) add(Calendar.DAY_OF_YEAR, -7)
        }.timeInMillis
        val week = usm.queryAndAggregateUsageStats(weekStart, now)
            .mapValues { it.value.totalTimeInForeground / 60_000 }
            .filterValues { it > 0 }

        val month = usm.queryAndAggregateUsageStats(now - 28L * 24 * 3600 * 1000, now)
            .mapValues { it.value.totalTimeInForeground / 60_000 }
            .filterValues { it > 0 }

        val homes = AppsRepo.homePackages(ctx)
        val counts = HashMap<String, Int>()
        val events = usm.queryEvents(now - 28L * 24 * 3600 * 1000, now)
        val e = UsageEvents.Event()
        while (events.hasNextEvent()) {
            events.getNextEvent(e)
            @Suppress("DEPRECATION")
            if (e.eventType != UsageEvents.Event.MOVE_TO_FOREGROUND) continue
            if (e.packageName == ctx.packageName || e.packageName in homes || "settings" in e.packageName) continue
            if (TimeSlots.bucket(e.timeStamp) == bucket) counts.merge(e.packageName, 1, Int::plus)
        }
        val fav = counts.maxByOrNull { it.value }?.key ?: Store.favoriteFromLaunches(bucket)
        return Usage(week, fav, month.ifEmpty { launches })
    }

    fun format(minutes: Long): String = I18n.s.duration(minutes)
}
