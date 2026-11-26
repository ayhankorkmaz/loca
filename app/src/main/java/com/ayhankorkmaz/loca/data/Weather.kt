package com.ayhankorkmaz.loca.data

import androidx.compose.ui.graphics.Color
import org.json.JSONObject
import java.net.URLEncoder
import kotlin.math.roundToInt

enum class Precip { NONE, RAIN, SNOW }

data class WeatherNow(
    val nowTemp: Int, val nowCode: Int, val isDay: Boolean,
    /** Son 15 dakikada ölçülen yağış (mm) ve kar (cm). */
    val nowRain: Double = 0.0, val nowSnow: Double = 0.0,
    val todayMax: Int, val todayMin: Int,
    val tmrMax: Int, val tmrMin: Int, val tmrCode: Int,
    val fahrenheit: Boolean = false,
)

/** Open-Meteo (anahtarsız). Konum: ayarlardaki şehir, yoksa IP'ye göre yaklaşık konum. */
object Weather {
    private data class Loc(val lat: Double, val lon: Double)

    private fun locate(city: String?, lang: String): Loc {
        if (city != null) runCatching {
            val q = URLEncoder.encode(city, "UTF-8")
            val r = JSONObject(Net.get("https://geocoding-api.open-meteo.com/v1/search?name=$q&count=1&language=$lang"))
                .getJSONArray("results").getJSONObject(0)
            return Loc(r.getDouble("latitude"), r.getDouble("longitude"))
        }
        runCatching {
            val j = JSONObject(Net.get("https://ipapi.co/json/"))
            return Loc(j.getDouble("latitude"), j.getDouble("longitude"))
        }
        return Loc(41.01, 28.97)
    }

    fun load(city: String?, fahrenheit: Boolean, lang: String): WeatherNow {
        val l = locate(city, lang)
        val j = JSONObject(
            Net.get(
                "https://api.open-meteo.com/v1/forecast?latitude=${l.lat}&longitude=${l.lon}" +
                    "&current=temperature_2m,weather_code,is_day,precipitation,rain,showers,snowfall" +
                    "&daily=weather_code,temperature_2m_max,temperature_2m_min&timezone=auto&forecast_days=2" +
                    (if (fahrenheit) "&temperature_unit=fahrenheit" else ""),
            ),
        )
        val c = j.getJSONObject("current")
        val d = j.getJSONObject("daily")
        fun arr(n: String) = d.getJSONArray(n)
        return WeatherNow(
            nowTemp = c.getDouble("temperature_2m").roundToInt(),
            nowCode = c.getInt("weather_code"),
            isDay = c.getInt("is_day") == 1,
            nowRain = c.optDouble("rain", 0.0) + c.optDouble("showers", 0.0),
            nowSnow = c.optDouble("snowfall", 0.0),
            todayMax = arr("temperature_2m_max").getDouble(0).roundToInt(),
            todayMin = arr("temperature_2m_min").getDouble(0).roundToInt(),
            tmrMax = arr("temperature_2m_max").getDouble(1).roundToInt(),
            tmrMin = arr("temperature_2m_min").getDouble(1).roundToInt(),
            tmrCode = arr("weather_code").getInt(1),
            fahrenheit = fahrenheit,
        )
    }

    /**
     * Ekrandaki yağmur/kar: yalnız ŞU ANKİ duruma göre (son 15 dk ölçülen yağış). Yarının tahmini karışmaz.
     * Ölçüm yoksa hava kartındaki şu anki durum (yağmurlu, karlı, fırtına) belirler.
     */
    fun precipNow(w: WeatherNow): Precip = when {
        w.nowSnow > 0.0 -> Precip.SNOW
        w.nowRain > 0.0 && w.nowTemp <= (if (w.fahrenheit) 32 else 0) -> Precip.SNOW
        w.nowRain > 0.0 -> Precip.RAIN
        // Ölçüm sıfır olsa da hava kartı yağmur/kar diyorsa ekranda da yağsın (kart ile animasyon uyumlu).
        else -> precip(w.nowCode)
    }

    fun precip(code: Int): Precip = when (code) {
        in 51..67, in 80..82, in 95..99 -> Precip.RAIN
        in 71..77, 85, 86 -> Precip.SNOW
        else -> Precip.NONE
    }

    fun icon(code: Int, day: Boolean): String = when (code) {
        0, 1 -> if (day) "☀" else "☾"
        2 -> "⛅"
        3 -> "☁"
        45, 48 -> "🌫"
        in 51..57 -> "🌦"
        in 61..67, in 80..82 -> "🌧"
        in 71..77, 85, 86 -> "❄"
        in 95..99 -> "⛈"
        else -> "☁"
    }

    fun text(code: Int): String = I18n.s.weatherText(code)

    fun tomorrowHint(w: WeatherNow): String = when {
        precip(w.tmrCode) == Precip.RAIN -> I18n.s.umbrella
        precip(w.tmrCode) == Precip.SNOW -> I18n.s.snowDress
        w.tmrMax <= (if (w.fahrenheit) 41 else 5) -> I18n.s.coldDress
        w.tmrCode <= 1 -> I18n.s.sunny
        else -> text(w.tmrCode)
    }

    fun cardColor(code: Int, day: Boolean): Color = when {
        precip(code) == Precip.RAIN -> Color(0xFF185FA5)
        precip(code) == Precip.SNOW -> Color(0xFF5B7FA6)
        code in 95..99 -> Color(0xFF3C3489)
        code <= 1 && day -> Color(0xFFC77A1E)
        code <= 1 -> Color(0xFF3B4A7A)
        else -> Color(0xFF4A5B70)
    }
}
