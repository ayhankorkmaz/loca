package com.ayhankorkmaz.loca.dream

import android.graphics.Color
import android.graphics.Typeface
import android.service.dreams.DreamService
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import coil3.load
import coil3.request.crossfade
import com.ayhankorkmaz.loca.data.CalendarRepo
import com.ayhankorkmaz.loca.data.DreamStyle
import com.ayhankorkmaz.loca.data.I18n
import com.ayhankorkmaz.loca.data.Store
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date

/** Bekleme ekranı: kamu malı tablolar (Wikimedia Commons), köşede saat ve yarının ilk toplantısı. */
class ArtDream : DreamService() {
    private val scope = MainScope()

    private data class Art(val url: String, val tr: String, val en: String) {
        val title: String get() = if (I18n.s.code == "tr") tr else en
    }

    private val arts = listOf(
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/e/ea/Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg/1920px-Van_Gogh_-_Starry_Night_-_Google_Art_Project.jpg", "Yıldızlı Gece · Vincent van Gogh, 1889", "The Starry Night · Vincent van Gogh, 1889"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/a/a5/Tsunami_by_hokusai_19th_century.jpg/1920px-Tsunami_by_hokusai_19th_century.jpg", "Kanagawa Açıklarında Büyük Dalga · Hokusai, 1831", "The Great Wave off Kanagawa · Hokusai, 1831"),
        Art("https://upload.wikimedia.org/wikipedia/commons/5/54/Claude_Monet%2C_Impression%2C_soleil_levant.jpg", "İzlenim, Gün Doğumu · Claude Monet, 1872", "Impression, Sunrise · Claude Monet, 1872"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/8/8a/Claude_Monet_-_The_Japanese_Footbridge.jpg/1920px-Claude_Monet_-_The_Japanese_Footbridge.jpg", "Japon Köprüsü · Claude Monet, 1899", "The Japanese Footbridge · Claude Monet, 1899"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/a/aa/Claude_Monet_-_Water_Lilies_-_1906%2C_Ryerson.jpg/1920px-Claude_Monet_-_Water_Lilies_-_1906%2C_Ryerson.jpg", "Nilüferler · Claude Monet, 1906", "Water Lilies · Claude Monet, 1906"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/1/1b/Claude_Monet_-_Woman_with_a_Parasol_-_Madame_Monet_and_Her_Son_-_Google_Art_Project.jpg/1920px-Claude_Monet_-_Woman_with_a_Parasol_-_Madame_Monet_and_Her_Son_-_Google_Art_Project.jpg", "Şemsiyeli Kadın · Claude Monet, 1875", "Woman with a Parasol · Claude Monet, 1875"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4a/Hovhannes_Aivazovsky_-_The_Ninth_Wave_-_Google_Art_Project.jpg/1920px-Hovhannes_Aivazovsky_-_The_Ninth_Wave_-_Google_Art_Project.jpg", "Dokuzuncu Dalga · İvan Ayvazovski, 1850", "The Ninth Wave · Ivan Aivazovsky, 1850"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/4/4a/Osman_Hamdi_Bey_-_The_Tortoise_Trainer_-_Google_Art_Project.jpg/1920px-Osman_Hamdi_Bey_-_The_Tortoise_Trainer_-_Google_Art_Project.jpg", "Kaplumbağa Terbiyecisi · Osman Hamdi Bey, 1906", "The Tortoise Trainer · Osman Hamdi Bey, 1906"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/d/d8/Pieter_Bruegel_the_Elder_-_Hunters_in_the_Snow_%28Winter%29_-_Google_Art_Project.jpg/1920px-Pieter_Bruegel_the_Elder_-_Hunters_in_the_Snow_%28Winter%29_-_Google_Art_Project.jpg", "Karda Avcılar · Pieter Bruegel, 1565", "The Hunters in the Snow · Pieter Bruegel, 1565"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/9/94/Turner%2C_J._M._W._-_The_Fighting_T%C3%A9m%C3%A9raire_tugged_to_her_last_Berth_to_be_broken.jpg/1920px-Turner%2C_J._M._W._-_The_Fighting_T%C3%A9m%C3%A9raire_tugged_to_her_last_Berth_to_be_broken.jpg", "Savaşan Téméraire · J. M. W. Turner, 1839", "The Fighting Temeraire · J. M. W. Turner, 1839"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/6/68/Vincent_van_Gogh_-_Almond_blossom_-_Google_Art_Project.jpg/1920px-Vincent_van_Gogh_-_Almond_blossom_-_Google_Art_Project.jpg", "Badem Çiçekleri · Vincent van Gogh, 1890", "Almond Blossoms · Vincent van Gogh, 1890"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b9/Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpg/1920px-Caspar_David_Friedrich_-_Wanderer_above_the_sea_of_fog.jpg", "Sisler Denizi Üzerinde Gezgin · C. D. Friedrich, 1818", "Wanderer above the Sea of Fog · C. D. Friedrich, 1818"),
        Art("https://thumb.wikimedia.org/wikipedia/commons/thumb/b/b7/Georges_Seurat_-_A_Sunday_on_La_Grande_Jatte_--_1884_-_Google_Art_Project.jpg/1920px-Georges_Seurat_-_A_Sunday_on_La_Grande_Jatte_--_1884_-_Google_Art_Project.jpg", "La Grande Jatte'da Pazar · Georges Seurat, 1884", "A Sunday on La Grande Jatte · Georges Seurat, 1884"),
    )

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        isInteractive = false
        isFullscreen = true
        Store.init(this)
        val st = Store.settings.value
        val clockOnly = st.dreamStyle == DreamStyle.CLOCK

        val dp = resources.displayMetrics.density
        val image = ImageView(this).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
        val clock = TextView(this).apply {
            setTextColor(if (clockOnly) 0xFFFAC775.toInt() else Color.WHITE); textSize = if (clockOnly) 120f else 40f
            typeface = Typeface.SERIF; gravity = Gravity.END
        }
        val next = TextView(this).apply { setTextColor(0xFFD3D1C7.toInt()); textSize = 14f; gravity = Gravity.END }
        val caption = TextView(this).apply { setTextColor(0xFFB4B2A9.toInt()); textSize = 12f; gravity = Gravity.END }
        val corner = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding((16 * dp).toInt(), (10 * dp).toInt(), (16 * dp).toInt(), (10 * dp).toInt())
            if (!clockOnly) background = android.graphics.drawable.GradientDrawable().apply { setColor(0x990B0B0B.toInt()); cornerRadius = 14 * dp }
            gravity = if (clockOnly) Gravity.CENTER_HORIZONTAL else Gravity.END
            addView(clock); addView(next); if (!clockOnly) addView(caption)
        }
        val root = FrameLayout(this).apply {
            setBackgroundColor(0xFF0B0B0B.toInt())
            if (clockOnly) {
                clock.gravity = Gravity.CENTER; next.gravity = Gravity.CENTER
                addView(corner, FrameLayout.LayoutParams(-2, -2, Gravity.CENTER))
            } else {
                addView(image, FrameLayout.LayoutParams(-1, -1))
                addView(corner, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.END).apply {
                    setMargins(0, 0, (28 * dp).toInt(), (24 * dp).toInt())
                })
            }
        }
        setContentView(root)

        val fmt = SimpleDateFormat(if (st.clock24) "HH:mm" else "h:mm a", I18n.s.locale)
        scope.launch {
            while (isActive) {
                clock.text = fmt.format(Date())
                val first = if (!st.dreamAgenda) null
                else withContext(Dispatchers.IO) { CalendarRepo.tomorrow(this@ArtDream) }?.firstOrNull { !it.allDay }
                next.text = first?.let { I18n.s.dreamTomorrow(fmt.format(Date(it.start)), it.title) } ?: ""
                next.visibility = if (first == null) android.view.View.GONE else android.view.View.VISIBLE
                // Yalnız saat görünümünde ekran izi kalmasın diye saat yavaşça yer değiştirir.
                if (clockOnly) corner.animate().translationX((-60..60).random() * dp).translationY((-40..40).random() * dp).setDuration(4000).start()
                delay(20_000)
            }
        }
        if (!clockOnly) scope.launch {
            val list = arts.shuffled()
            var i = 0
            while (isActive) {
                val a = list[i % list.size]
                var failed = false
                image.load(a.url) {
                    crossfade(1200)
                    listener(onError = { _, _ -> failed = true })
                }
                caption.text = a.title
                i++
                // Yüklenemezse 10 sn sonra sıradakine geç, yüklenirse ayardaki süre kadar kalsın.
                var waited = 0L
                while (isActive && waited < st.dreamMinutes * 60_000L) {
                    delay(10_000); waited += 10_000
                    if (failed) break
                }
            }
        }
    }

    override fun onDetachedFromWindow() {
        scope.cancel()
        super.onDetachedFromWindow()
    }
}
