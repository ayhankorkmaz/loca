package com.ayhankorkmaz.loca.data

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import org.json.JSONArray
import org.json.JSONObject

data class PanoMessage(val text: String, val from: String?, val at: Long)

enum class SortMode { CUSTOM, USAGE, ALPHA }
enum class DreamStyle { ART, CLOCK }

/** Kullanıcının bütün tercihleri. Tek parça JSON olarak saklanır; yedek de bu JSON'dur. */
data class Settings(
    val name: String? = null,
    val city: String? = null,
    val markets: String? = null,
    /** "auto" (cihaz dili), "tr" ya da "en". */
    val lang: String = "auto",
    val fahrenheit: Boolean = false,
    val clock24: Boolean = true,
    val showGreeting: Boolean = true,
    val showMarkets: Boolean = true,
    val showWeather: Boolean = true,
    val showCalendar: Boolean = true,
    val showPano: Boolean = true,
    val showUsage: Boolean = true,
    val showSlogans: Boolean = true,
    val showPrecip: Boolean = true,
    val sort: SortMode = SortMode.CUSTOM,
    /** Özel sıralama: paket adları. Listede olmayan yeni uygulamalar sona eklenir. */
    val order: List<String> = emptyList(),
    val hidden: Set<String> = emptySet(),
    /** Uygulama kartındaki alt satırın kullanıcı yazdığı hâli (paket -> metin). */
    val lines: Map<String, String> = emptyMap(),
    val dreamStyle: DreamStyle = DreamStyle.ART,
    val dreamMinutes: Int = 5,
    val dreamAgenda: Boolean = true,
) {
    fun toJson(): JSONObject = JSONObject().apply {
        put("version", 1)
        name?.let { put("name", it) }
        city?.let { put("city", it) }
        markets?.let { put("markets", it) }
        put("lang", lang)
        put("fahrenheit", fahrenheit); put("clock24", clock24)
        put("showGreeting", showGreeting); put("showMarkets", showMarkets); put("showWeather", showWeather)
        put("showCalendar", showCalendar); put("showPano", showPano); put("showUsage", showUsage)
        put("showSlogans", showSlogans); put("showPrecip", showPrecip)
        put("sort", sort.name)
        put("order", JSONArray(order))
        put("hidden", JSONArray(hidden.toList()))
        put("lines", JSONObject().apply { lines.forEach { (k, v) -> put(k, v) } })
        put("dreamStyle", dreamStyle.name); put("dreamMinutes", dreamMinutes); put("dreamAgenda", dreamAgenda)
    }

    companion object {
        val DREAM_MINUTES = listOf(1, 5, 15, 30)

        private fun JSONObject.str(k: String, max: Int): String? =
            if (has(k) && !isNull(k)) optString(k).trim().take(max).ifBlank { null } else null

        private fun JSONArray?.strings(): List<String> =
            if (this == null) emptyList() else (0 until length()).mapNotNull { optString(it).takeIf(String::isNotBlank) }

        /** Bozuk ya da eksik alanlar varsayılana düşer; bilinmeyen alanlar yok sayılır. */
        fun fromJson(j: JSONObject): Settings {
            val d = Settings()
            val linesObj = j.optJSONObject("lines")
            return Settings(
                name = j.str("name", 24),
                city = j.str("city", 40),
                markets = j.str("markets", 120),
                lang = j.optString("lang", d.lang).takeIf { it in setOf("auto", "tr", "en") } ?: d.lang,
                fahrenheit = j.optBoolean("fahrenheit", d.fahrenheit),
                clock24 = j.optBoolean("clock24", d.clock24),
                showGreeting = j.optBoolean("showGreeting", d.showGreeting),
                showMarkets = j.optBoolean("showMarkets", d.showMarkets),
                showWeather = j.optBoolean("showWeather", d.showWeather),
                showCalendar = j.optBoolean("showCalendar", d.showCalendar),
                showPano = j.optBoolean("showPano", d.showPano),
                showUsage = j.optBoolean("showUsage", d.showUsage),
                showSlogans = j.optBoolean("showSlogans", d.showSlogans),
                showPrecip = j.optBoolean("showPrecip", d.showPrecip),
                sort = runCatching { SortMode.valueOf(j.optString("sort")) }.getOrDefault(d.sort),
                order = j.optJSONArray("order").strings().distinct(),
                hidden = j.optJSONArray("hidden").strings().toSet(),
                lines = linesObj?.keys()?.asSequence()
                    ?.mapNotNull { k -> linesObj.optString(k).trim().take(60).ifBlank { null }?.let { k to it } }
                    ?.toMap() ?: emptyMap(),
                dreamStyle = runCatching { DreamStyle.valueOf(j.optString("dreamStyle")) }.getOrDefault(d.dreamStyle),
                dreamMinutes = j.optInt("dreamMinutes", d.dreamMinutes).takeIf { it in DREAM_MINUTES } ?: d.dreamMinutes,
                dreamAgenda = j.optBoolean("dreamAgenda", d.dreamAgenda),
            )
        }
    }
}

/** Uygulamanın küçük kalıcı durumu: ayarlar, pano notu, açılış sayıları. */
object Store {
    private lateinit var prefs: SharedPreferences

    val settings = MutableStateFlow(Settings())
    val message = MutableStateFlow<PanoMessage?>(null)
    /** Test için: ADB ile geçici yağmur/kar (kalıcı değil, süreç kapanınca biter). */
    val forcedPrecip = MutableStateFlow<Precip?>(null)
    var token: String = "0000"
        private set

    fun init(ctx: Context) {
        if (::prefs.isInitialized) return
        prefs = ctx.getSharedPreferences("loca", Context.MODE_PRIVATE)
        token = prefs.getString("token", null) ?: newToken()
        settings.value = prefs.getString("settings", null)
            ?.let { runCatching { Settings.fromJson(JSONObject(it)) }.getOrNull() } ?: Settings()
        I18n.lang.value = settings.value.lang
        prefs.getString("msg_text", null)?.let {
            message.value = PanoMessage(it, prefs.getString("msg_from", null), prefs.getLong("msg_at", 0L))
        }
    }

    @Synchronized
    fun update(change: (Settings) -> Settings) {
        val next = change(settings.value)
        prefs.edit(commit = true) { putString("settings", next.toJson().toString()) }
        settings.value = next
        I18n.lang.value = next.lang
    }

    fun exportJson(): String = settings.value.toJson().toString(2)

    /** Yedekten geri yükleme. Başarılıysa true. */
    fun importJson(text: String): Boolean {
        val s = runCatching { Settings.fromJson(JSONObject(text.trim())) }.getOrNull() ?: return false
        update { s }
        return true
    }

    fun resetSettings() = update { Settings() }

    fun newToken(): String {
        val t = (1000..9999).random().toString()
        prefs.edit { putString("token", t) }
        token = t
        return t
    }

    fun postMessage(text: String, from: String?) {
        val m = PanoMessage(text.trim().take(140), from?.trim()?.take(24)?.ifBlank { null }, System.currentTimeMillis())
        prefs.edit(commit = true) {
            putString("msg_text", m.text); putString("msg_from", m.from); putLong("msg_at", m.at)
        }
        message.value = m
    }

    fun clearMessage() {
        prefs.edit(commit = true) { remove("msg_text"); remove("msg_from"); remove("msg_at") }
        message.value = null
    }

    fun setName(name: String?) = update { it.copy(name = name?.trim()?.take(24)?.ifBlank { null }) }
    fun setCity(c: String?) = update { it.copy(city = c?.trim()?.take(40)?.ifBlank { null }) }
    fun setMarkets(list: String?) = update { it.copy(markets = list?.trim()?.take(120)?.ifBlank { null }) }

    fun recordLaunch(bucket: Int, pkg: String) {
        val key = "launch_${bucket}_$pkg"
        prefs.edit { putInt(key, prefs.getInt(key, 0) + 1) }
    }

    /** Kullanım istatistiği izni yoksa: bu zaman diliminde en çok açılan uygulama. */
    fun favoriteFromLaunches(bucket: Int): String? =
        prefs.all.entries
            .filter { it.key.startsWith("launch_${bucket}_") }
            .maxByOrNull { (it.value as? Int) ?: 0 }
            ?.key?.removePrefix("launch_${bucket}_")

    /** Bütün zaman dilimlerinde toplam açılış sayısı (paket -> sayı). Anahtar: launch_<dilim>_<paket>. */
    fun launchTotals(): Map<String, Int> {
        val out = HashMap<String, Int>()
        prefs.all.forEach { (k, v) ->
            if (k.startsWith("launch_") && v is Int) out.merge(k.substringAfter('_').substringAfter('_'), v, Int::plus)
        }
        return out
    }
}
