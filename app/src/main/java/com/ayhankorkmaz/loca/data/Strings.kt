package com.ayhankorkmaz.loca.data

import androidx.compose.runtime.mutableStateOf
import java.util.Locale

/**
 * Ekrandaki bütün metinler. Dil Ayarlar > Dil'den seçilir; "Otomatik" cihaz dilini izler
 * (Türkçe değilse İngilizce). Yeni bir dil eklemek için bu arayüzü uygulayan bir nesne yazıp [I18n.s]'e bağlamak yeter.
 */
interface Strings {
    val code: String
    val locale: Locale

    // Ana ekran
    fun greeting(hour: Int): String
    val addName: String
    val datePattern: String
    val today: String
    val tonight: String
    val tomorrow: String
    fun weatherText(code: Int): String
    val umbrella: String
    val snowDress: String
    val coldDress: String
    val sunny: String
    val pressOk: String
    fun thisWeek(d: String): String
    fun duration(minutes: Long): String
    fun slotLabel(dayOfWeek: Int, slot: Int): String
    fun classic(slot: String): String
    fun events(n: Int): String
    val allDay: String
    val liveNow: String
    val calendarNotLinked: String
    val tomorrowFree: String
    val pano: String
    val panoEmpty: String
    val panoWrite: String
    val noNetwork: String
    fun ago(ms: Long): String
    val untitled: String
    val nameDialogTitle: String
    val save: String
    val cancel: String
    val nameDialogHint: String
    val settings: String
    val appTag: String
    val appLine: String
    val fallbackLine: String
    fun brandTag(key: String): String
    fun brandLine(key: String): String
    val goldGram: String
    val goldOunce: String
    val defaultMarkets: String
    fun dreamTomorrow(time: String, title: String): String

    // Ayarlar ekranı
    val secApps: String
    val secHome: String
    val secDream: String
    val secLang: String
    val secBackup: String
    val backToClose: String
    val sortTitle: String
    val sortCustom: String
    val sortUsage: String
    val sortAlpha: String
    val appsHelp: String
    val appsUsageHelp: String
    val moving: String
    val hide: String
    val show: String
    val hiddenTag: String
    val on: String
    val off: String
    val tGreeting: String
    val tMarkets: String
    val tWeather: String
    val tCalendar: String
    val tPano: String
    val tUsage: String
    val tSlogans: String
    val tPrecip: String
    val nameRow: String
    val cityRow: String
    val marketsRow: String
    val automatic: String
    val cityDialog: String
    val cityHint: String
    val marketsDialog: String
    val marketsHint: String
    val dreamStyle: String
    val dreamArt: String
    val dreamClock: String
    val dreamEvery: String
    fun minutes(n: Int): String
    val dreamAgenda: String
    val dreamSystem: String
    val dreamSystemHelp: String
    val open: String
    val langRow: String
    val langAuto: String
    val tempRow: String
    val clockRow: String
    val h24: String
    val h12: String
    val backupHelp: String
    val resetRow: String
    val resetConfirm: String
    val resetDone: String
    val version: String
    val developer: String
    val source: String

    val tvSettings: String
    val homeKeyRow: String
    val homeKeyHelp: String
    val resetHelp: String
    val tvSettingsHelp: String
    val uninstallRow: String
    val uninstallHelp: String
    fun uninstallBlocked(disabled: String): String
    // Telefon panosu
    val pTitle: String
    val pSent: String
    val pSaved: String
    val pChips: List<Pair<String, String>>
    val pPlaceholder: String
    val pFrom: String
    val pSend: String
    val pCurrent: String
    val pNone: String
    val pRemove: String
    val pName: String
    val pMarketsHelp: String
    val pSettingsHelp: String
    val pLinesTitle: String
    val pLinesHelp: String
    val pBackupTitle: String
    val pDownload: String
    val pRestore: String
    val pRestoreHelp: String
    val pRestored: String
    val pRestoreFail: String
    val pDenied: String
    val pMoreOnTv: String
}

object Tr : Strings {
    override val code = "tr"
    override val locale: Locale = Locale.forLanguageTag("tr-TR")
    private val days = listOf("Pazar", "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi")

    override fun greeting(hour: Int) = when (hour) {
        in 5..11 -> "Günaydın"; in 12..17 -> "İyi günler"; in 18..23 -> "İyi akşamlar"; else -> "İyi geceler"
    }
    override val addName = "+ adını ekle"
    override val datePattern = "d MMMM EEEE"
    override val today = "Bugün"
    override val tonight = "Bu gece"
    override val tomorrow = "Yarın"
    override fun weatherText(code: Int) = when (code) {
        0 -> "Açık"; 1 -> "Az bulutlu"; 2 -> "Parçalı bulutlu"; 3 -> "Kapalı"; 45, 48 -> "Sisli"
        in 51..57 -> "Çiseliyor"; in 61..67, in 80..82 -> "Yağmurlu"; in 71..77, 85, 86 -> "Karlı"
        in 95..99 -> "Fırtınalı"; else -> "Bulutlu"
    }
    override val umbrella = "Şemsiyeyi unutma"
    override val snowDress = "Kar var, sıkı giyin"
    override val coldDress = "Soğuk, sıkı giyin"
    override val sunny = "Güneşli bir gün"
    override val pressOk = "Tamam'a bas"
    override fun thisWeek(d: String) = "Bu hafta $d"
    override fun duration(minutes: Long): String {
        val h = minutes / 60; val m = minutes % 60
        return when { h == 0L -> "$m dk"; m == 0L -> "$h sa"; else -> "$h sa $m dk" }
    }
    override fun slotLabel(dayOfWeek: Int, slot: Int) =
        days[dayOfWeek - 1] + " " + when (slot) { 0 -> "sabahı"; 1 -> "öğleni"; 2 -> "akşamı"; else -> "gecesi" }
    override fun classic(slot: String) = "$slot klasiği"
    override fun events(n: Int) = "$n etkinlik"
    override val allDay = "Tüm gün"
    override val liveNow = "Şimdi"
    override val calendarNotLinked = "Takvim bağlı değil. Cihazdaki Google hesabında takvim senkronu açılınca burada."
    override val tomorrowFree = "Yarın boş, keyfine bak."
    override val pano = "📌 Pano"
    override val panoEmpty = "Henüz not yok. QR'ı telefonla okut, yaz; burada belirsin."
    override val panoWrite = "Panoya yaz"
    override val noNetwork = "Ağ yok"
    override fun ago(ms: Long): String {
        val m = ms / 60_000
        return when { m < 2 -> "az önce"; m < 60 -> "$m dk önce"; else -> "${m / 60} sa önce" }
    }
    override val untitled = "(başlıksız)"
    override val nameDialogTitle = "Ekranda hangi ad görünsün?"
    override val save = "Kaydet"
    override val cancel = "Vazgeç"
    override val nameDialogHint = "Telefondan da değiştirebilirsin: Pano > Ayarlar."
    override val settings = "Ayarlar"
    override val appTag = "Uygulama"
    override val appLine = "Hadi bakalım"
    override val fallbackLine = "Ne açalım?"
    override fun brandTag(key: String) = when (key) {
        "netflix" -> "Akşam klasiği"; "youtube" -> "Kısa mola"; "tod" -> "Maç havası"; "hbo" -> "Dizi maratonu"
        "prime" -> "Film gecesi"; "kids" -> "Minikler için"; "disney" -> "Aile saati"; "spotify" -> "Arka plan müziği"
        else -> appTag
    }
    override fun brandLine(key: String) = when (key) {
        "netflix" -> "Mısırlar hazırsa başlayalım"; "youtube" -> "Bir video daha, sonra yatıyoruz"
        "tod" -> "Kanepe hazır, düdük çalmak üzere"; "hbo" -> "Bir bölüm daha, söz"; "prime" -> "Bu akşam bir film mi?"
        "kids" -> "Çizgi film zamanı"; "disney" -> "Herkes koltuğa"; "spotify" -> "Ev biraz ses istiyor"
        else -> appLine
    }
    override val goldGram = "Gram altın"
    override val goldOunce = "Ons altın $"
    override val defaultMarkets = "USD, EUR, ALTIN, BIST100"
    override fun dreamTomorrow(time: String, title: String) = "Yarın $time · $title"

    override val secApps = "Uygulamalar"
    override val secHome = "Ana ekran"
    override val secDream = "Ekran koruyucu"
    override val secLang = "Dil ve birimler"
    override val secBackup = "Sistem ve yedek"
    override val backToClose = "Geri tuşu: kapat"
    override val sortTitle = "Sıralama"
    override val sortCustom = "Benim sıram"
    override val sortUsage = "En çok kullanılan"
    override val sortAlpha = "Alfabetik"
    override val appsHelp = "Bir uygulamada Tamam'a bas, yukarı/aşağı ile taşı, Tamam ile bırak. Sağdaki düğme gizler ya da gösterir."
    override val appsUsageHelp = "Son 4 haftanın izleme süresine göre dizilir. Elle taşımaya başlarsan \"Benim sıram\"a geçer."
    override val moving = "taşınıyor ↕"
    override val hide = "Gizle"
    override val show = "Göster"
    override val hiddenTag = "gizli"
    override val on = "Açık"
    override val off = "Kapalı"
    override val tGreeting = "Selamlama ve ad"
    override val tMarkets = "Piyasa kartları"
    override val tWeather = "Hava durumu"
    override val tCalendar = "Takvim"
    override val tPano = "Pano (telefondan not)"
    override val tUsage = "Haftalık izleme süresi"
    override val tSlogans = "Kart sloganları"
    override val tPrecip = "Yağmur ve kar animasyonu"
    override val nameRow = "Ad"
    override val cityRow = "Hava için şehir"
    override val marketsRow = "Piyasa listesi"
    override val automatic = "Otomatik"
    override val cityDialog = "Hava durumu hangi şehir için?"
    override val cityHint = "Boş bırakırsan konum ağdan bulunur."
    override val marketsDialog = "Hangi piyasalar görünsün?"
    override val marketsHint = "Virgülle ayır, en fazla 8: USD, EUR, GBP, ALTIN, BIST100, BIST30, BTC, ETH, ONS, BRENT, SP500, NASDAQ ya da hisse kodu (THYAO)."
    override val dreamStyle = "Görünüm"
    override val dreamArt = "Tablolar"
    override val dreamClock = "Yalnız saat"
    override val dreamEvery = "Tablo değişimi"
    override fun minutes(n: Int) = "$n dk"
    override val dreamAgenda = "Yarının ilk etkinliği"
    override val dreamSystem = "Ne zaman açılsın"
    override val dreamSystemHelp = "Bekleme süresini ve ekran koruyucuyu açıp kapatmayı Android ayarları yönetir."
    override val open = "Aç"
    override val langRow = "Dil"
    override val langAuto = "Cihaz dili"
    override val tempRow = "Sıcaklık"
    override val clockRow = "Saat"
    override val h24 = "24 saat"
    override val h12 = "12 saat (ÖÖ/ÖS)"
    override val backupHelp = "Ayarlarını telefondan yedekle: QR'ı okut, Pano sayfasının en altındaki Yedek bölümünden indir ya da geri yükle."
    override val resetRow = "Loca ayarlarını sıfırla"
    override val resetConfirm = "Emin misin? Bir daha bas."
    override val resetDone = "Ayarlar sıfırlandı"
    override val version = "Sürüm"
    override val developer = "Geliştirici"
    override val source = "Kaynak kod"
    override val tvSettings = "TV ayarları"
    override val homeKeyRow = "⚠ HOME tuşu Loca'yı açmıyor"
    override val homeKeyHelp = "\"Loca: HOME tuşu\" servisi kapalı, bu yüzden HOME TV'nin kendi ana ekranına gidiyor. Tamam'a bas, açılan erişilebilirlik ayarlarında \"Loca: HOME tuşu\"nu aç."
    override val resetHelp = "Ad, uygulama sırası ve gizlenenler, kartlar, sloganlar, dil, birimler ve ekran koruyucu ilk hâline döner. Pano notu kalır, Loca kurulu kalır."
    override val tvSettingsHelp = "Android'in kendi ayarları: ağ, ses, ekran, uygulamalar, geliştirici seçenekleri."
    override val uninstallRow = "Loca'yı kaldır"
    override val uninstallHelp = "Android onay isteyecek. Loca kalkınca HOME tuşu TV'nin kendi ana ekranına döner; ayarların ve notların silinir."
    override fun uninstallBlocked(disabled: String) =
        "Loca şu an TV'deki tek ana ekran" + (if (disabled.isNotEmpty()) " ($disabled kapalı)" else "") +
            ". Buradan kaldırırsan TV ana ekransız kalır. Bilgisayardan kaldır: github.com/ayhankorkmaz/loca > Kaldırma."

    override val pTitle = "Panoya yaz"
    override val pSent = "Gönderildi, TV'de görünüyor."
    override val pSaved = "Ayarlar kaydedildi."
    override val pChips = listOf(
        "Yemek hazır" to "Yemek hazır, sofraya!", "Geliyorum" to "Geliyorum, 10 dakikaya evdeyim",
        "Ekmek al" to "Ekmek al", "Önce ödev" to "Ödevler bitince TV",
    )
    override val pPlaceholder = "Mesajını yaz"
    override val pFrom = "Kimden (isteğe bağlı)"
    override val pSend = "Gönder"
    override val pCurrent = "Ekrandaki not: "
    override val pNone = "Ekranda not yok."
    override val pRemove = "Ekrandaki notu kaldır"
    override val pName = "Ekrandaki ad"
    override val pMarketsHelp = marketsHint + " Dörtten fazlaysa ekranda sırayla döner."
    override val pSettingsHelp = "Boş bırakırsan şehir ağ konumundan, piyasa varsayılan listeden gelir."
    override val pLinesTitle = "Kart sloganları"
    override val pLinesHelp = "Uygulama kartının alt satırı. Boş bırakılanda varsayılan yazı görünür."
    override val pBackupTitle = "Yedek"
    override val pDownload = "Ayarları indir (loca-ayarlar.json)"
    override val pRestore = "Geri yükle"
    override val pRestoreHelp = "Yedek dosyasını seç ya da içeriğini aşağıya yapıştır."
    override val pRestored = "Ayarlar geri yüklendi."
    override val pRestoreFail = "Bu yedek okunamadı, hiçbir şey değişmedi."
    override val pDenied = "Bu bağlantı eski. TV'deki QR'ı yeniden okut."
    override val pMoreOnTv = "Sıralama, gizleme, kartlar, dil ve ekran koruyucu: TV'de uygulama satırının sonundaki ⚙ Ayarlar."
}

object En : Strings {
    override val code = "en"
    override val locale: Locale = Locale.US
    private val days = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    override fun greeting(hour: Int) = when (hour) {
        in 5..11 -> "Good morning"; in 12..17 -> "Good afternoon"; in 18..23 -> "Good evening"; else -> "Good night"
    }
    override val addName = "+ add your name"
    override val datePattern = "EEEE, MMMM d"
    override val today = "Today"
    override val tonight = "Tonight"
    override val tomorrow = "Tomorrow"
    override fun weatherText(code: Int) = when (code) {
        0 -> "Clear"; 1 -> "Mostly clear"; 2 -> "Partly cloudy"; 3 -> "Overcast"; 45, 48 -> "Foggy"
        in 51..57 -> "Drizzle"; in 61..67, in 80..82 -> "Rain"; in 71..77, 85, 86 -> "Snow"
        in 95..99 -> "Storms"; else -> "Cloudy"
    }
    override val umbrella = "Take an umbrella"
    override val snowDress = "Snow ahead, dress warm"
    override val coldDress = "Cold, dress warm"
    override val sunny = "A sunny day"
    override val pressOk = "Press OK"
    override fun thisWeek(d: String) = "This week $d"
    override fun duration(minutes: Long): String {
        val h = minutes / 60; val m = minutes % 60
        return when { h == 0L -> "${m}m"; m == 0L -> "${h}h"; else -> "${h}h ${m}m" }
    }
    override fun slotLabel(dayOfWeek: Int, slot: Int) =
        days[dayOfWeek - 1] + " " + when (slot) { 0 -> "morning"; 1 -> "afternoon"; 2 -> "evening"; else -> "night" }
    override fun classic(slot: String) = "Your $slot pick"
    override fun events(n: Int) = if (n == 1) "1 event" else "$n events"
    override val allDay = "All day"
    override val liveNow = "Now"
    override val calendarNotLinked = "No calendar yet. Turn on calendar sync for the Google account on this device."
    override val tomorrowFree = "Nothing tomorrow. Enjoy."
    override val pano = "📌 Board"
    override val panoEmpty = "No notes yet. Scan the QR with your phone and write one."
    override val panoWrite = "Write a note"
    override val noNetwork = "No network"
    override fun ago(ms: Long): String {
        val m = ms / 60_000
        return when { m < 2 -> "just now"; m < 60 -> "$m min ago"; else -> "${m / 60} h ago" }
    }
    override val untitled = "(untitled)"
    override val nameDialogTitle = "Which name should we show?"
    override val save = "Save"
    override val cancel = "Cancel"
    override val nameDialogHint = "You can also change it from your phone: Board > Settings."
    override val settings = "Settings"
    override val appTag = "App"
    override val appLine = "Here we go"
    override val fallbackLine = "What shall we open?"
    override fun brandTag(key: String) = when (key) {
        "netflix" -> "Evening classic"; "youtube" -> "Quick break"; "tod" -> "Match time"; "hbo" -> "Series marathon"
        "prime" -> "Movie night"; "kids" -> "For the little ones"; "disney" -> "Family time"; "spotify" -> "Background music"
        else -> appTag
    }
    override fun brandLine(key: String) = when (key) {
        "netflix" -> "Popcorn ready? Let's start"; "youtube" -> "One more video, then bed"
        "tod" -> "Couch ready, kick-off soon"; "hbo" -> "One more episode, promise"; "prime" -> "A film tonight?"
        "kids" -> "Cartoon time"; "disney" -> "Everyone on the couch"; "spotify" -> "The house wants some sound"
        else -> appLine
    }
    override val goldGram = "Gold (gram)"
    override val goldOunce = "Gold oz $"
    override val defaultMarkets = "SP500, NASDAQ, BTC, ETH"
    override fun dreamTomorrow(time: String, title: String) = "Tomorrow $time · $title"

    override val secApps = "Apps"
    override val secHome = "Home screen"
    override val secDream = "Screensaver"
    override val secLang = "Language & units"
    override val secBackup = "System & backup"
    override val backToClose = "Back: close"
    override val sortTitle = "Order"
    override val sortCustom = "My order"
    override val sortUsage = "Most used"
    override val sortAlpha = "A to Z"
    override val appsHelp = "Press OK on an app, move it with up/down, press OK to drop it. The button on the right hides or shows it."
    override val appsUsageHelp = "Sorted by watch time over the last 4 weeks. Moving an app by hand switches to \"My order\"."
    override val moving = "moving ↕"
    override val hide = "Hide"
    override val show = "Show"
    override val hiddenTag = "hidden"
    override val on = "On"
    override val off = "Off"
    override val tGreeting = "Greeting and name"
    override val tMarkets = "Market cards"
    override val tWeather = "Weather"
    override val tCalendar = "Calendar"
    override val tPano = "Board (notes from your phone)"
    override val tUsage = "Weekly watch time"
    override val tSlogans = "Card slogans"
    override val tPrecip = "Rain and snow animation"
    override val nameRow = "Name"
    override val cityRow = "City for weather"
    override val marketsRow = "Market list"
    override val automatic = "Automatic"
    override val cityDialog = "Weather for which city?"
    override val cityHint = "Leave it empty to detect it from your network."
    override val marketsDialog = "Which markets should we show?"
    override val marketsHint = "Comma separated, up to 8: SP500, NASDAQ, BTC, ETH, GOLD, BRENT or any Yahoo Finance symbol (AAPL, EURUSD=X)."
    override val dreamStyle = "Style"
    override val dreamArt = "Paintings"
    override val dreamClock = "Clock only"
    override val dreamEvery = "Change painting every"
    override fun minutes(n: Int) = "$n min"
    override val dreamAgenda = "Tomorrow's first event"
    override val dreamSystem = "When it starts"
    override val dreamSystemHelp = "The idle timeout and turning the screensaver on or off live in Android settings."
    override val open = "Open"
    override val langRow = "Language"
    override val langAuto = "Device language"
    override val tempRow = "Temperature"
    override val clockRow = "Clock"
    override val h24 = "24-hour"
    override val h12 = "12-hour (AM/PM)"
    override val backupHelp = "Back up your settings from your phone: scan the QR and use the Backup section at the bottom of the Board page."
    override val resetRow = "Reset Loca settings"
    override val resetConfirm = "Sure? Press again."
    override val resetDone = "Settings reset"
    override val version = "Version"
    override val developer = "Developer"
    override val source = "Source code"
    override val tvSettings = "TV settings"
    override val homeKeyRow = "⚠ HOME doesn't open Loca"
    override val homeKeyHelp = "The \"Loca: HOME button\" service is off, so HOME goes to the TV's own home screen. Press OK and turn on \"Loca: HOME button\" in the accessibility settings that open."
    override val resetHelp = "Name, app order and hidden apps, cards, slogans, language, units and screensaver go back to how they were at install. The board note and Loca itself stay."
    override val tvSettingsHelp = "Android's own settings: network, sound, display, apps, developer options."
    override val uninstallRow = "Uninstall Loca"
    override val uninstallHelp = "Android will ask to confirm. HOME then goes back to the TV's own home screen; your Loca settings and notes are deleted."
    override fun uninstallBlocked(disabled: String) =
        "Loca is the only home screen on this TV" + (if (disabled.isNotEmpty()) " ($disabled is disabled)" else "") +
            ". Removing it here would leave the TV without one. Remove it from a computer: github.com/ayhankorkmaz/loca > Uninstall."

    override val pTitle = "Write on the board"
    override val pSent = "Sent, it's on the TV."
    override val pSaved = "Settings saved."
    override val pChips = listOf(
        "Dinner's ready" to "Dinner's ready, come to the table!", "On my way" to "On my way, home in 10 minutes",
        "Grab bread" to "Grab some bread", "Homework first" to "TV after homework",
    )
    override val pPlaceholder = "Write your message"
    override val pFrom = "From (optional)"
    override val pSend = "Send"
    override val pCurrent = "On screen: "
    override val pNone = "No note on screen."
    override val pRemove = "Remove the note"
    override val pName = "Name on screen"
    override val pMarketsHelp = marketsHint + " With more than four, the TV cycles through them."
    override val pSettingsHelp = "Leave the city empty to detect it from your network, and the markets empty for the default list."
    override val pLinesTitle = "Card slogans"
    override val pLinesHelp = "The second line on each app card. Leave it empty for the default."
    override val pBackupTitle = "Backup"
    override val pDownload = "Download settings (loca-settings.json)"
    override val pRestore = "Restore"
    override val pRestoreHelp = "Pick a backup file or paste its contents below."
    override val pRestored = "Settings restored."
    override val pRestoreFail = "Couldn't read that backup. Nothing changed."
    override val pDenied = "This link is out of date. Scan the QR on the TV again."
    override val pMoreOnTv = "Order, hiding, cards, language and screensaver: ⚙ Settings at the end of the app row on the TV."
}

object I18n {
    /** Compose bu değeri okuyan her yeri dil değişince yeniden çizer (Store günceller). */
    internal val lang = mutableStateOf("auto")

    val s: Strings
        get() = when (lang.value) {
            "tr" -> Tr
            "en" -> En
            else -> if (Locale.getDefault().language == "tr") Tr else En
        }
}
