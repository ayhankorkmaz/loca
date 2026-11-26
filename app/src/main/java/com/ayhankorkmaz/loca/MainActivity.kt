package com.ayhankorkmaz.loca

import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Bundle
import com.ayhankorkmaz.loca.data.Precip
import com.ayhankorkmaz.loca.data.Store
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.mutableIntStateOf
import androidx.core.content.ContextCompat
import com.ayhankorkmaz.loca.ui.HomeScreen

class MainActivity : ComponentActivity() {
    private val permTick = mutableIntStateOf(0)

    private val askPerms = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        permTick.intValue++
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val demo = BuildConfig.DEBUG && intent.getBooleanExtra("demo", false)
        val needed = listOf(Manifest.permission.READ_CALENDAR, Manifest.permission.READ_CONTACTS)
            .filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (needed.isNotEmpty() && !demo) askPerms.launch(needed.toTypedArray())
        applyTestExtras(intent)
        setContent { HomeScreen(demo = demo, permTick = permTick.intValue) }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        // Debug: ana ekran zaten açıkken "demo" ile gelinirse örnek verilerle yeniden başlat (ekran görüntüleri için).
        if (BuildConfig.DEBUG && intent.hasExtra("demo") && intent.getBooleanExtra("demo", false) != this.intent.getBooleanExtra("demo", false)) {
            setIntent(intent); recreate(); return
        }
        applyTestExtras(intent)
    }

    /** Test: adb shell am start -n com.ayhankorkmaz.loca/.MainActivity --es hava yagmur|kar|normal */
    private fun applyTestExtras(i: Intent?) {
        when (i?.getStringExtra("hava")) {
            "yagmur" -> Store.forcedPrecip.value = Precip.RAIN
            "kar" -> Store.forcedPrecip.value = Precip.SNOW
            "normal" -> Store.forcedPrecip.value = null
        }
    }

    @Deprecated("Ana ekranda geri tuşu bir şey yapmaz")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        // Ana ekran: geri tuşu yok sayılır.
    }
}
