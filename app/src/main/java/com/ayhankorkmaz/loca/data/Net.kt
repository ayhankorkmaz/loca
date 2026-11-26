package com.ayhankorkmaz.loca.data

import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

object Net {
    private const val UA = "Mozilla/5.0 (Linux; Android TV) LocaLauncher/0.7"
    private const val TOOL_UA = "LocaLauncher/0.7 (Android TV home screen; okhttp)"

    val client: OkHttpClient = OkHttpClient.Builder()
        .callTimeout(20, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val req = chain.request()
            // Wikimedia, tarayıcı taklidi yapan istemcileri reddediyor; kendimizi açıkça tanıtıyoruz.
            val ua = if (req.url.host.endsWith("wikimedia.org")) TOOL_UA else UA
            chain.proceed(req.newBuilder().header("User-Agent", ua).build())
        }
        .build()

    fun get(url: String): String =
        client.newCall(Request.Builder().url(url).build()).execute().use { r ->
            val body = r.body.string()
            check(r.isSuccessful) { "HTTP ${r.code} ${url.take(80)} :: ${body.take(300)}" }
            body
        }
}
