package com.ayhankorkmaz.loca.home

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import com.ayhankorkmaz.loca.MainActivity
import com.ayhankorkmaz.loca.data.AppsRepo

/**
 * HOME tuşunu Loca'ya yönlendirir; TV'nin kendi ana ekranı kapatılmadan.
 *
 * Android TV 11+ cihazlarda stok ana ekran açık kaldıkça HOME ona gider ve varsayılan ana ekran ayarı bunu değiştirmez.
 * Bu servis (1) HOME tuşunu yakalayıp Loca'yı açar, (2) açılışta ya da bir uygulamadan dönerken stok ana ekran öne gelirse
 * Loca'yı açar. Ekran içeriği okunmaz; yalnız öne gelen pencerenin paket adına bakılır.
 * Böylece stok ana ekran hep açık kalır: Loca kaldırılınca TV kendiliğinden eski hâline döner.
 */
class HomeKeyService : AccessibilityService() {
    private var stockHomes: Set<String> = emptySet()
    private var lastJump = 0L

    override fun onServiceConnected() {
        refresh()
    }

    private fun refresh() {
        stockHomes = runCatching { AppsRepo.otherHomes(this).toSet() }.getOrDefault(emptySet())
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_HOME) return false
        if (event.action == KeyEvent.ACTION_UP) goHome()
        return true
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event?.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return
        if (stockHomes.isEmpty()) refresh()
        if (pkg in stockHomes) goHome()
    }

    private fun goHome() {
        // Aynı anda gelen tuş + pencere olayı iki kez açmasın.
        val now = SystemClock.uptimeMillis()
        if (now - lastJump < 400) return
        lastJump = now
        runCatching {
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED),
            )
        }
    }

    override fun onInterrupt() {}

    companion object {
        /** Servis Android'in erişilebilirlik ayarlarında açık mı. */
        fun isEnabled(ctx: android.content.Context): Boolean {
            val list = android.provider.Settings.Secure.getString(ctx.contentResolver, android.provider.Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
            val me = android.content.ComponentName(ctx, HomeKeyService::class.java)
            return list.split(':').any { android.content.ComponentName.unflattenFromString(it) == me }
        }
    }
}
