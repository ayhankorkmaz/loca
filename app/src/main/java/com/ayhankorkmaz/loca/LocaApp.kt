package com.ayhankorkmaz.loca

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.network.okhttp.OkHttpNetworkFetcherFactory
import com.ayhankorkmaz.loca.data.Net
import com.ayhankorkmaz.loca.data.Store
import com.ayhankorkmaz.loca.pano.PanoServer

class LocaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Store.init(this)
        SingletonImageLoader.setSafe { ctx ->
            ImageLoader.Builder(ctx)
                .components { add(OkHttpNetworkFetcherFactory(callFactory = { Net.client })) }
                .build()
        }
        PanoServer.startIfNeeded(this)
    }
}
