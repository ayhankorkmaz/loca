# Loca

**Android TV için sakin, kişisel bir ana ekran.** Xiaomi Mi TV Stick 4K için yazıldı; çoğu Android TV / Google TV cihazında çalışır.

[English](README.md)

![Loca ana ekranı](docs/screenshots/home-tr.png)

Cihazın kendi ana ekranı reklam ve istemediğin satırlarla dolu. Loca onun yerine tek bir ekran koyar: saat, birkaç piyasa kartı, hava, yarının takvimi, evden birinin bıraktığı not ve senin seçtiğin sırayla uygulamaların.

## Özellikler

- **Uygulamalar senin sıranla.** Kumandayla taşı, hiç açmadıklarını gizle ya da en çok kullanılana veya alfabeye göre dizdir. Xiaomi'nin kendi sistem uygulamaları hiç görünmez.
- **Saate göre öne çıkan kart.** Loca o saatte genelde açtığın uygulamayla açılır ("Perşembe akşamı klasiği") ve bu haftaki izleme süresini gösterir.
- **Piyasa.** En fazla 8 kalem, gün içi eğriyle: döviz, gram altın, BIST, kripto, hisse kodu ya da herhangi bir Yahoo Finance sembolü.
- **Hava.** Bu gece ve yarın; gerçekten yağıyorsa ekranda hafif yağmur ya da kar.
- **Takvim.** Bugünün kalanı ve yarın, cihazdaki Google hesabından.
- **Aile panosu.** QR'ı telefonla okut, not yaz, TV'de belirsin. Yalnız ev Wi-Fi'sinde ve kodla çalışır.
- **Ekran koruyucu.** Kamu malı tablolar (Van Gogh, Hokusai, Monet, Osman Hamdi Bey...) ya da yavaşça yer değiştiren sade bir saat.
- **Kırpmadan HOME.** Android TV 11+'da Loca, TV'nin kendi ana ekranını kapatmak yerine HOME tuşunu küçük bir erişilebilirlik servisiyle alır; kaldırınca her şey yerine gelir.
- **TV'de ayarlar.** Uygulama satırının sonunda ⚙ Ayarlar: sıra, gizleme, ana ekran kartları, sloganlar, dil, °C/°F, 12/24 saat, ekran koruyucu ve Android'in kendi TV ayarlarına kısayol (Mi kumandasında ayarlar tuşu yok).
- **Yedek.** Ayarlarını telefondan JSON olarak indir, sıfırlamadan sonra geri yükle.
- **Türkçe ve İngilizce.** Cihaz dilini izler ya da birini seçersin.
- **Hesap yok, API anahtarı yok, takip yok.**

## Gerçek cihazda (Mi TV Stick 4K)

Doğrudan TV'den alınmış ekran görüntüleri. Pano QR kodu bulanıklaştırıldı.

<img src="docs/screenshots/tv/home-tr.png" alt="Mi TV Stick 4K'de Loca" width="100%">

<img src="docs/screenshots/tv/settings-apps.png" width="49%"> <img src="docs/screenshots/tv/settings-home.png" width="49%">
<img src="docs/screenshots/tv/settings-screensaver.png" width="49%"> <img src="docs/screenshots/tv/settings-language.png" width="49%">
<img src="docs/screenshots/tv/settings-system.png" width="49%"> <img src="docs/screenshots/tv/screensaver.png" width="49%">

## Kurmadan önce

Loca bir hobi projesi ve olduğu gibi paylaşılıyor. Lütfen önce bunu oku.

- **Biraz teknik bilgi ister.** TV'de geliştirici seçeneklerini ve hata ayıklamayı açarsın, bilgisayardan komut çalıştırırsın ya da bunu bir yapay zeka ajanına yaptırırsın.
- **TV'nin sistem ayarlarını değiştirir:** ana ekran uygulamasını, ekran koruyucuyu ve HOME tuşunu alan bir erişilebilirlik servisini (**Loca: HOME tuşu**). Kaldırınca hepsi geri alınır (bkz. [Kaldırma](#kaldırma)). Xiaomi Mi TV Stick 4K (Android TV 11) ve Android TV emülatöründe denendi; başka cihaz ve Android sürümleri farklı davranabilir.
- **İş bitince hata ayıklamayı kapat.** Ağ üzerinden hata ayıklama açıkken Wi-Fi'ndeki herhangi bir cihaz TV'ye bağlanmayı isteyebilir. Geliştirici seçeneklerinden USB hata ayıklamayı ve ağ üzerinden hata ayıklamayı kapat. Yalnız Loca'yı bilgisayardan güncellemek ya da kaldırmak için yeniden açman gerekir.
- **Yapay zeka ajanı bilgisayarında gerçek komutlar çalıştırır.** Ne yapacağını oku, her adımı sen onayla.
- **Telefon panosu** ev ağında çalışan küçük bir web sunucusudur; yalnız TV'nde görünen 4 haneli kodla korunur.
- **Garanti yok, sorumluluk kabul edilmez.** Loca'yı kurmak ve kullanmak kendi sorumluluğundadır. Ortaya çıkabilecek hiçbir sorun, veri kaybı ya da zarardan geliştirici sorumlu tutulamaz. Bkz. [MIT lisansı](LICENSE).
- Loca bağımsız bir projedir; Xiaomi, Google ya da herhangi bir yayın servisiyle bağı yoktur, onlar tarafından desteklenmez. Adlar ve logolar sahiplerine aittir.

## Claude ile kur

Önce [Kurmadan önce](#kurmadan-önce) bölümünü oku. En kolayı: kurulumu bir yapay zeka kod ajanına bırak. [Claude Code](https://claude.com/claude-code) (ya da bilgisayarında komut çalıştırabilen başka bir ajan) açıp şunu olduğu gibi yapıştır:

```text
https://github.com/ayhankorkmaz/loca reposunu indir ve içindeki CLAUDE.md'ye göre Loca'yı Android TV'me ana ekran olarak kur. TV'yi Wi-Fi ağımda kendin bul, TV'de benim yapmam gerekenleri söyle.
```

TV'ni ağda kendisi bulur, APK'yı indirir, ADB'yi kurar, Loca'yı kurup ana ekran yapar. Android TV 11 ve sonrasında (Mi TV Stick 4K dahil) HOME tuşu normalde TV'nin kendi ana ekranına gider. Loca onu kapatmaz: **Loca: HOME tuşu** adlı küçük bir erişilebilirlik servisi HOME'a basınca Loca'yı açar. Ekranda hiçbir şeyi okumaz. Loca'yı kaldırınca TV tam eskisi gibi olur. İzlediği adımlar [CLAUDE.md](CLAUDE.md) içinde. Sana kalan iki iş var:

1. TV'de geliştirici modunu aç: **Ayarlar > Cihaz Tercihleri > Hakkında**, **Derleme**'ye 7 kez bas, sonra **Geliştirici seçenekleri > USB hata ayıklama**.
2. TV'de çıkan **"USB hata ayıklamaya izin verilsin mi?"** sorusunu onayla.

Bilgisayar ve TV aynı Wi-Fi'de olmalı. Yalnız sohbet eden bir asistan bunu yapamaz, bilgisayarındaki terminale erişmesi gerekir.

## Elle kurulum

ADB kurulu bir bilgisayar ve aynı ağdaki TV gerekiyor.

1. TV'de: **Ayarlar > Cihaz Tercihleri > Hakkında**, **Derleme**ye yedi kez bas, geliştirici seçenekleri açılır. Sonra **Geliştirici seçenekleri > USB hata ayıklama** (cihazda varsa **Ağ üzerinden hata ayıklama** da).
2. [Releases](../../releases/latest) sayfasından `Loca.apk` ve `install.sh` dosyalarını aynı klasöre indir.
3. APK ile `install.sh`'nin olduğu klasörde çalıştır:

```bash
bash install.sh 192.168.1.20:5555
```

TV'nin IP adresini kullan (Ayarlar > Ağ). Adres vermezsen betik cihazı ağda arar. APK'yı kurar, takvim ve kullanım izinlerini verir, Loca'yı ana ekran ve ekran koruyucu yapar, **Loca: HOME tuşu** erişilebilirlik servisini açar ve HOME'a basıp Loca'nın açıldığını kontrol eder. TV'nin kendi ana ekranı açık kalır. Servisin işe yaramadığı bir cihazda betik onun yerine TV'nin ana ekranını kapatır (`--keep-launcher` bunu engeller); `uninstall.sh` geri açar. İlk seferde TV'de çıkan "USB hata ayıklamaya izin verilsin mi?" sorusunu onayla.

HOME tuşu hâlâ başka bir launcher'ı açıyorsa onu kapat:

```bash
bash install.sh 192.168.1.20:5555 --disable com.spocky.projengmenu
```

## Ayarlar

| Nerede | Ne |
| --- | --- |
| TV: uygulama satırının sonundaki ⚙ Ayarlar | Sıra ve gizleme, ana ekran kartları, ad, şehir, piyasa listesi, dil, birimler, saat, ekran koruyucu, Android TV ayarları, sıfırlama, kaldırma |
| Telefon: pano kartındaki QR | Not, ad, şehir, piyasa listesi, kart sloganları, yedek ve geri yükleme |

Derleme, veri kaynakları ve kodun haritası için [README.md](README.md).

## Kaldırma

**TV'den:** ⚙ Ayarlar (uygulama satırının sonunda) > **Sistem ve yedek** > **Loca'yı kaldır**, sonra onayla. HOME tuşu TV'nin kendi ana ekranına döner, TV eskisi gibi olur. Loca'daki ayarların ve notların uygulamayla birlikte silinir. (Loca 0.9.1 veya öncesiyle kurulmuş TV'lerde kurulumda TV'nin kendi ana ekranı kapatılmıştı; orada düğme yerine uyarı görürsün. Bir kez `bash install.sh` ile güncelle ya da Claude veya `uninstall.sh` ile kaldır.)

**Claude ile:** [Claude Code](https://claude.com/claude-code)'a şunu olduğu gibi yapıştır:

```text
https://github.com/ayhankorkmaz/loca reposunu indir ve içindeki CLAUDE.md'deki "Removing Loca" adımlarına göre Loca'yı Android TV'mden tamamen kaldır. TV'yi Wi-Fi ağımda kendin bul. Kurulumda kapatılmış bir ana ekran varsa geri aç, ekran koruyucuyu varsayılana döndür, sonunda HOME tuşunun TV'nin kendi ana ekranını açtığını kontrol et ve neyi değiştirdiğini bana söyle.
```

**Elle:** `uninstall.sh` dosyasının olduğu klasörde (repoda ve [sürüm sayfasında](../../releases/latest) var):

```bash
bash uninstall.sh
```

TV'yi bulur, ekran koruyucuyu sıfırlar, başka ana ekran kalmayacaksa kapatılmış olanı geri açar, Loca'yı kaldırır ve ana ekrana döner.
TV'yi bulamazsa adresi ver (`bash uninstall.sh 192.168.1.20:5555`); belirli bir ana ekranı geri açmak için `--enable PAKET`.
Windows'ta: `adb uninstall com.ayhankorkmaz.loca`, kapattığın ana ekran varsa `adb shell pm enable PAKET`.

## Lisans

MIT. Geliştirici: [Ayhan Korkmaz](https://x.com/ayhankorkmaz_).
