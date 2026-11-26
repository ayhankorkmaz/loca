package com.ayhankorkmaz.loca.pano

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import com.ayhankorkmaz.loca.data.AppsRepo
import com.ayhankorkmaz.loca.data.Store
import com.ayhankorkmaz.loca.data.TvApp
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import fi.iki.elonen.NanoHTTPD
import java.net.Inet4Address

/**
 * Aile panosu: launcher'ın içinde, yalnız ev ağında çalışan küçük web sunucusu.
 * QR -> http://<stick-ip>:<port>/?k=<kod>. Kod olmadan mesaj kabul edilmez.
 */
class PanoServer(private val ctx: Context, port: Int) : NanoHTTPD(port) {

    /** Ana ekrandaki sırayla, gizlenenler dahil bütün uygulamalar (slogan formu için). */
    private fun apps(): List<TvApp> = runCatching {
        AppsRepo.arrange(AppsRepo.load(ctx), Store.settings.value, emptyMap())
    }.getOrDefault(emptyList())

    override fun serve(session: IHTTPSession): Response {
        val body = HashMap<String, String>()
        if (session.method == Method.POST) runCatching { session.parseBody(body) }
        val p = session.parameters.mapValues { it.value.firstOrNull().orEmpty() }
        if (p["k"] != Store.token) return html(Response.Status.FORBIDDEN, Page.denied())
        val post = session.method == Method.POST
        fun page(n: Page.Notice = Page.Notice.NONE, open: String? = null) =
            html(Response.Status.OK, Page.form(Store.token, apps(), n, open))
        return when {
            session.uri == "/gonder" && post -> {
                val text = p["text"].orEmpty()
                if (text.isNotBlank()) Store.postMessage(text, p["from"])
                page(if (text.isNotBlank()) Page.Notice.SENT else Page.Notice.NONE)
            }
            session.uri == "/sil" && post -> { Store.clearMessage(); page() }
            session.uri == "/ayar" && post -> {
                Store.update {
                    it.copy(
                        name = p["name"]?.trim()?.take(24)?.ifBlank { null },
                        city = p["city"]?.trim()?.take(40)?.ifBlank { null },
                        markets = p["markets"]?.trim()?.take(120)?.ifBlank { null },
                    )
                }
                page(Page.Notice.SAVED, "ayar")
            }
            session.uri == "/slogan" && post -> {
                val lines = p.filterKeys { it.startsWith("l_") }
                    .mapKeys { it.key.removePrefix("l_") }
                    .mapValues { it.value.trim().take(60) }
                    .filterValues { it.isNotEmpty() }
                // Formda görünmeyen (gizli) uygulamaların yazıları korunur.
                Store.update { s -> s.copy(lines = s.lines.filterKeys { it in s.hidden } + lines) }
                page(Page.Notice.SAVED, "slogan")
            }
            session.uri == "/yedek" -> newFixedLengthResponse(Response.Status.OK, "application/json; charset=utf-8", Store.exportJson())
                .apply { addHeader("Content-Disposition", "attachment; filename=\"loca-settings.json\"") }
            session.uri == "/geri" && post -> {
                val ok = Store.importJson(p["json"].orEmpty())
                page(if (ok) Page.Notice.RESTORED else Page.Notice.RESTORE_FAIL, "yedek")
            }
            else -> page()
        }
    }

    private fun html(status: Response.Status, s: String): Response =
        newFixedLengthResponse(status, "text/html; charset=utf-8", s)

    companion object {
        @Volatile var port: Int = 0
            private set
        private var instance: PanoServer? = null

        @Synchronized
        fun startIfNeeded(ctx: Context) {
            if (instance != null) return
            for (p in 8080..8090) {
                try {
                    val s = PanoServer(ctx.applicationContext, p)
                    s.start(SOCKET_READ_TIMEOUT, true)
                    instance = s; port = p
                    return
                } catch (_: Exception) {
                }
            }
        }

        fun localIp(ctx: Context): String? {
            val cm = ctx.getSystemService(ConnectivityManager::class.java)
            val lp = cm.getLinkProperties(cm.activeNetwork) ?: return null
            return lp.linkAddresses.map { it.address }
                .firstOrNull { it is Inet4Address && !it.isLoopbackAddress }?.hostAddress
        }

        fun url(ctx: Context): String? {
            val ip = localIp(ctx) ?: return null
            if (port == 0) return null
            return "http://$ip:$port/?k=${Store.token}"
        }

        fun qr(text: String, size: Int = 256): Bitmap {
            val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, size, size, mapOf(EncodeHintType.MARGIN to 1))
            val px = IntArray(size * size) { i -> if (m.get(i % size, i / size)) -0x1000000 else -0x1 }
            return Bitmap.createBitmap(px, size, size, Bitmap.Config.ARGB_8888)
        }
    }
}
