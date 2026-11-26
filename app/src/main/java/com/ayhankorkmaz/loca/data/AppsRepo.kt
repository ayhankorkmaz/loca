package com.ayhankorkmaz.loca.data

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.core.graphics.drawable.toBitmap
import androidx.palette.graphics.Palette
import java.util.Locale

/** Ekran renkleri: kart, yazı, arka plan ve köşe lekesi. key: tanınan servis (slogan metni [Strings]'ten gelir). */
data class Brand(
    val bg: Color, val fg: Color, val deep: Color, val blob: Color,
    val key: String? = null, val short: String? = null,
) {
    val tag: String get() = key?.let { I18n.s.brandTag(it) } ?: I18n.s.appTag
    val line: String get() = key?.let { I18n.s.brandLine(it) } ?: I18n.s.appLine
}

data class TvApp(val pkg: String, val label: String, val intent: Intent?, val brand: Brand)

object AppsRepo {
    private val tr = Locale.forLanguageTag("tr-TR")

    private fun b(bg: Long, fg: Long, deep: Long, blob: Long, key: String, short: String) =
        Brand(Color(bg), Color(fg), Color(deep), Color(blob), key, short)

    private val brands = mapOf(
        "netflix" to b(0xFFB3261E, 0xFFFFFFFF, 0xFF3A0D0A, 0xFF5A1612, "netflix", "Netflix"),
        "youtube" to b(0xFFFFFFFF, 0xFFE24B4A, 0xFF2A1414, 0xFF5A1E1E, "youtube", "YouTube"),
        "tod" to b(0xFFEF9F27, 0xFF1B1B1A, 0xFF3A2410, 0xFF6A4210, "tod", "TOD"),
        "hbo" to b(0xFF7F77DD, 0xFFFFFFFF, 0xFF1E1A44, 0xFF3C3489, "hbo", "HBO Max"),
        "prime" to b(0xFF378ADD, 0xFFFFFFFF, 0xFF0C2440, 0xFF123A66, "prime", "Prime"),
        "kids" to b(0xFFFAC775, 0xFFA32D2D, 0xFF3A2A10, 0xFF6A4A12, "kids", "Kids"),
        "disney" to b(0xFF1D9E75, 0xFFFFFFFF, 0xFF082E26, 0xFF0F5A46, "disney", "Disney+"),
        "spotify" to b(0xFF639922, 0xFFFFFFFF, 0xFF16300A, 0xFF2C5410, "spotify", "Spotify"),
    )
    private val order = listOf("netflix", "youtube", "tod", "hbo", "prime", "kids", "disney", "spotify")

    val fallbackBrand = Brand(Color(0xFF2A3F57), Color(0xFFFFFFFF), Color(0xFF0F2236), Color(0xFF1D3F63))

    fun brandFor(key: String): Brand = brands.getValue(key)

    fun keyOf(label: String, pkg: String): String? {
        val l = label.lowercase(tr)
        return when {
            "netflix" in l -> "netflix"
            "youtube" in l && "kids" in l -> "kids"
            "youtube" in l && "music" !in l -> "youtube"
            l == "tod" || l.startsWith("tod ") || "digiturk" in pkg || "beonetv" in pkg || "beinconnect" in pkg -> "tod"
            "hbo" in l || l == "max" -> "hbo"
            "prime" in l -> "prime"
            "disney" in l -> "disney"
            "spotify" in l -> "spotify"
            else -> null
        }
    }

    fun load(ctx: Context): List<TvApp> {
        val pm = ctx.packageManager
        var infos = pm.queryIntentActivities(
            Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LEANBACK_LAUNCHER), 0,
        )
        if (infos.isEmpty()) {
            infos = pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER), 0)
        }
        return infos
            .distinctBy { it.activityInfo.packageName }
            .filter { it.activityInfo.packageName != ctx.packageName && it.activityInfo.packageName !in homePackages(ctx) }
            .filterNot { isVendorApp(it.activityInfo.packageName) }
            .map { ri ->
                val pkg = ri.activityInfo.packageName
                val label = ri.loadLabel(pm).toString()
                val key = keyOf(label, pkg)
                val brand = key?.let { brands[it] } ?: paletteBrand(ri.loadIcon(pm).toBitmap(48, 48))
                val intent = pm.getLeanbackLaunchIntentForPackage(pkg) ?: pm.getLaunchIntentForPackage(pkg)
                Triple(order.indexOf(key).let { if (it < 0) 100 else it }, label, TvApp(pkg, brand.short ?: label, intent, brand))
            }
            .sortedWith(compareBy({ it.first }, { it.second.lowercase(tr) }))
            .map { it.third }
    }

    /** Xiaomi'nin kendi uygulamaları (Miracast, PatchWall, Mi servisleri...) satırda hiç görünmez, ayarlarda da listelenmez. */
    private val vendorPrefixes = listOf("com.xiaomi.", "com.mitv.", "com.miui.", "com.duokan.")

    fun isVendorApp(pkg: String) = vendorPrefixes.any { pkg.startsWith(it) }

    /** Ana ekran (launcher) uygulamaları: satırda ve "en çok açılan" hesabında yer almazlar. */
    fun homePackages(ctx: Context): Set<String> =
        ctx.packageManager.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), 0)
            .map { it.activityInfo.packageName }.toSet()

    private val settingsFallbacks = setOf("com.android.settings", "com.android.tv.settings")

    /** Loca dışında şu an açık olan ana ekranlar (Ayarlar'ın yedek ekranı sayılmaz). */
    fun otherHomes(ctx: Context): List<String> =
        homePackages(ctx).filter { it != ctx.packageName && it !in settingsFallbacks }

    /** Kapatılmış (disable) ana ekran uygulamalarının adları: kurulumda kapatılmış olabilirler. */
    fun disabledHomes(ctx: Context): List<String> {
        val pm = ctx.packageManager
        val flags = PackageManager.MATCH_DISABLED_COMPONENTS or PackageManager.MATCH_DISABLED_UNTIL_USED_COMPONENTS
        return pm.queryIntentActivities(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME), flags)
            .map { it.activityInfo }
            .filter { ai ->
                ai.packageName != ctx.packageName && ai.packageName !in settingsFallbacks &&
                    runCatching { pm.getApplicationEnabledSetting(ai.packageName) }.getOrNull().let {
                        it == PackageManager.COMPONENT_ENABLED_STATE_DISABLED_USER || it == PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    }
            }
            .map { runCatching { it.applicationInfo.loadLabel(pm).toString() }.getOrDefault(it.packageName) }
            .distinct()
    }

    private fun paletteBrand(bmp: android.graphics.Bitmap): Brand {
        val p = Palette.from(bmp).generate()
        val c = Color(p.getVibrantColor(p.getDominantColor(0xFF2A3F57.toInt())))
        val fg = if (c.luminance() > 0.55f) Color(0xFF1B1B1A) else Color.White
        return Brand(c, fg, lerp(c, Color.Black, 0.8f), lerp(c, Color.Black, 0.55f))
    }

    /**
     * Kullanıcının seçtiği sıra. [load] varsayılan sırayla gelir (bilinen servisler önde, gerisi alfabetik);
     * gizlenenler de listede kalır, ana ekran onları ayrıca süzer.
     */
    fun arrange(apps: List<TvApp>, s: Settings, totals: Map<String, Long>): List<TvApp> = when (s.sort) {
        SortMode.ALPHA -> apps.sortedBy { it.label.lowercase(I18n.s.locale) }
        SortMode.USAGE -> apps.withIndex()
            .sortedWith(compareByDescending<IndexedValue<TvApp>> { totals[it.value.pkg] ?: 0L }.thenBy { it.index })
            .map { it.value }
        SortMode.CUSTOM -> if (s.order.isEmpty()) apps else {
            val pos = s.order.withIndex().associate { it.value to it.index }
            apps.withIndex()
                .sortedWith(compareBy<IndexedValue<TvApp>> { pos[it.value.pkg] ?: (s.order.size + it.index) })
                .map { it.value }
        }
    }

    fun launch(ctx: Context, app: TvApp): Boolean {
        val i = app.intent ?: return false
        return try {
            ctx.startActivity(Intent(i).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (e: Exception) {
            false
        }
    }

    @Suppress("unused")
    private fun PackageManager.safeLabel(pkg: String) =
        runCatching { getApplicationLabel(getApplicationInfo(pkg, 0)).toString() }.getOrNull()
}
