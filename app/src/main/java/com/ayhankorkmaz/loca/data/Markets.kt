package com.ayhankorkmaz.loca.data

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class Quote(val label: String, val value: Double, val changePct: Double, val points: List<Double>, val decimals: Int) {
    fun valueText(): String {
        val pattern = if (decimals == 0) "#,##0" else "#,##0." + "0".repeat(decimals)
        return DecimalFormat(pattern, DecimalFormatSymbols(I18n.s.locale)).format(value)
    }

    fun changeText(): String {
        val sym = DecimalFormatSymbols(I18n.s.locale)
        val s = DecimalFormat("0.0", sym).format(kotlin.math.abs(changePct))
        val r = Math.round(changePct * 10) / 10.0
        return when {
            r > 0 -> "+$s%"
            r < 0 -> "−$s%"
            else -> "0${sym.decimalSeparator}0%"
        }
    }
}

/**
 * Kurlar, altın, endeks ve hisseler. Kaynak: Yahoo Finance grafik uç noktası (anahtarsız, gecikmeli olabilir).
 * Liste ayarlardan gelir: "USD, EUR, ALTIN, BIST100, THYAO" gibi.
 */
object Markets {
    /** Liste boşsa: dile göre varsayılan (Türkçe: kur + altın + BIST, İngilizce: ABD endeksleri + kripto). */
    val DEFAULT: String get() = I18n.s.defaultMarkets
    private const val OUNCE_GRAMS = 31.1034768

    private data class Chart(val price: Double, val prev: Double, val points: List<Double>)

    private data class Spec(val label: String, val symbol: String)

    private val aliases = mapOf(
        "USD" to Spec("USD", "USDTRY=X"), "DOLAR" to Spec("USD", "USDTRY=X"),
        "EUR" to Spec("EUR", "EURTRY=X"), "EURO" to Spec("EUR", "EURTRY=X"),
        "GBP" to Spec("GBP", "GBPTRY=X"), "STERLİN" to Spec("GBP", "GBPTRY=X"),
        "BIST100" to Spec("BIST 100", "XU100.IS"), "XU100" to Spec("BIST 100", "XU100.IS"),
        "BIST30" to Spec("BIST 30", "XU030.IS"), "XU030" to Spec("BIST 30", "XU030.IS"),
        "BTC" to Spec("BTC $", "BTC-USD"), "ETH" to Spec("ETH $", "ETH-USD"),
        "ONS" to Spec("ONS", "GC=F"), "GOLD" to Spec("ONS", "GC=F"), "BRENT" to Spec("Brent $", "BZ=F"),
        "SP500" to Spec("S&P 500", "^GSPC"), "NASDAQ" to Spec("Nasdaq", "^IXIC"),
    )
    private val goldWords = setOf("ALTIN", "GRAM", "GRAMALTIN")

    /** Kullanıcının yazdığı listeyi temizler; en fazla 8 kalem. */
    fun parse(list: String?): List<String> =
        (list?.takeIf { it.isNotBlank() } ?: DEFAULT)
            .split(',', ';', ' ', '\n').map { it.trim().uppercase(Locale.forLanguageTag("tr-TR")) }
            .map { it.replace('İ', 'I') }
            .filter { it.isNotEmpty() }.distinct().take(8)

    private fun specOf(token: String): Spec = aliases[token]
        ?: aliases[token.replace('I', 'İ')]
        ?: if (token.any { it == '=' || it == '-' || it == '.' || it == '^' }) Spec(token.substringBefore('.'), token)
        // Türkçede bilinmeyen kısa ad Borsa İstanbul hissesidir (THYAO -> THYAO.IS); diğer dillerde Yahoo sembolü olduğu gibi (AAPL).
        else if (I18n.s.code == "tr") Spec(token, "$token.IS") else Spec(token, token)

    /** Gün içi seri + günlük kapanışlardan doğru "önceki kapanış". */
    private fun chart(symbol: String): Chart {
        val enc = java.net.URLEncoder.encode(symbol, "UTF-8")
        val intraday = JSONObject(Net.get("https://query1.finance.yahoo.com/v8/finance/chart/$enc?range=1d&interval=15m"))
            .getJSONObject("chart").getJSONArray("result").getJSONObject(0)
        val meta = intraday.getJSONObject("meta")
        val price = meta.getDouble("regularMarketPrice")
        val closes = intraday.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0).optJSONArray("close")
        val pts = buildList {
            if (closes != null) for (i in 0 until closes.length()) if (!closes.isNull(i)) add(closes.getDouble(i))
        }

        // Yahoo'nun chartPreviousClose alanı bazen bir gün eski kalıyor (BIST 100, 2026-11-25); günlük seriden kendimiz buluyoruz.
        val prev = runCatching {
            val daily = JSONObject(Net.get("https://query1.finance.yahoo.com/v8/finance/chart/$enc?range=10d&interval=1d"))
                .getJSONObject("chart").getJSONArray("result").getJSONObject(0)
            val off = daily.getJSONObject("meta").optLong("gmtoffset", 0)
            val ts = daily.getJSONArray("timestamp")
            val dc = daily.getJSONObject("indicators").getJSONArray("quote").getJSONObject(0).getJSONArray("close")
            val today = Math.floorDiv(meta.getLong("regularMarketTime") + off, 86_400L)
            var p: Double? = null
            for (i in 0 until ts.length()) {
                if (dc.isNull(i)) continue
                if (Math.floorDiv(ts.getLong(i) + off, 86_400L) < today) p = dc.getDouble(i)
            }
            p
        }.getOrNull() ?: meta.optDouble("chartPreviousClose", price)
        return Chart(price, prev, pts)
    }

    private fun pct(now: Double, prev: Double) = if (prev == 0.0) 0.0 else (now - prev) / prev * 100

    private fun decimalsFor(v: Double) = if (v >= 1000) 0 else 2

    suspend fun load(list: String?): List<Quote> = coroutineScope {
        val tokens = parse(list)
        val needUsd = tokens.any { it in goldWords }
        val usd = if (needUsd) async { runCatching { chart("USDTRY=X") }.getOrNull() } else null
        val gold = if (needUsd) async { runCatching { chart("GC=F") }.getOrNull() } else null
        tokens.map { t ->
            async {
                runCatching {
                    if (t in goldWords) {
                        val u = usd!!.await()!!
                        val g = gold!!.await()!!
                        val gram = g.price * u.price / OUNCE_GRAMS
                        Quote(I18n.s.goldGram, gram, pct(gram, g.prev * u.prev / OUNCE_GRAMS), g.points.map { it * u.price / OUNCE_GRAMS }, 0)
                    } else {
                        val s = specOf(t)
                        val c = chart(s.symbol)
                        Quote(if (s.label == "ONS") I18n.s.goldOunce else s.label, c.price, pct(c.price, c.prev), c.points, decimalsFor(c.price))
                    }
                }.getOrNull()
            }
        }.awaitAll().filterNotNull()
    }
}
