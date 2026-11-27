# Loca

**A calm, personal home screen for Android TV.** Built for the Xiaomi Mi TV Stick 4K, works on most Android TV / Google TV devices.

[Türkçe](README.tr.md)

![Loca home screen](docs/screenshots/home-en.png)

The stock launcher is a wall of ads and rows you never asked for. Loca replaces it with one screen that shows what you actually look at: the time, a few market tickers, the weather, tomorrow's calendar, a note from someone at home, and your apps in the order you choose.

## Features

- **Your apps, your order.** Reorder with the remote, hide the ones you never open, or sort by most used or A to Z. Xiaomi's own system apps never show up.
- **A hero card that knows the time of day.** Loca opens on the app you usually watch at this hour ("Your Thursday evening pick") and shows this week's watch time.
- **Markets.** Up to 8 tickers with intraday sparklines: indices, FX, gold, crypto, any Yahoo Finance symbol or Borsa Istanbul stock.
- **Weather.** Tonight and tomorrow, with a soft rain or snow animation when it's actually raining or snowing.
- **Calendar.** Today's remaining events and tomorrow's, from the Google account on the device.
- **Family board.** Scan the QR with your phone, write a note, and it pops up on the TV. Works only on your home Wi-Fi, protected by a code.
- **Screensaver.** Public-domain paintings (Van Gogh, Hokusai, Monet, Osman Hamdi Bey...) or a quiet drifting clock.
- **HOME without hacks.** On Android TV 11+ Loca takes the HOME button through a small accessibility service instead of switching off the TV's own home screen, so uninstalling puts everything back.
- **Settings on the TV.** ⚙ Settings sits at the end of the app row: order, hide, home-screen cards, slogans, language, °C/°F, 12/24h, screensaver, plus a shortcut to Android's own TV settings (the Mi remote has no settings button).
- **Backup.** Download your settings as JSON from your phone and restore them after a reset.
- **Turkish and English.** Follows the device language, or pick one.
- **No accounts, no API keys, no tracking.**

![Settings](docs/screenshots/settings-en.png)

## On a real Mi TV Stick 4K

Straight from the TV (screen captures, Turkish UI). The board's QR code is blurred.

<img src="docs/screenshots/tv/home-tr.png" alt="Loca on a Mi TV Stick 4K" width="100%">

<img src="docs/screenshots/tv/settings-apps.png" width="49%"> <img src="docs/screenshots/tv/settings-home.png" width="49%">
<img src="docs/screenshots/tv/settings-screensaver.png" width="49%"> <img src="docs/screenshots/tv/settings-language.png" width="49%">
<img src="docs/screenshots/tv/settings-system.png" width="49%"> <img src="docs/screenshots/tv/screensaver.png" width="49%">

## Before you install

Loca is a hobby project, shared as is. Please read this first.

- **It takes some technical comfort.** You turn on developer options and debugging on your TV and run commands from a computer, or let an AI agent run them for you.
- **It changes system settings on your TV:** the home app, the screensaver, and an accessibility service (**Loca: HOME button**) that takes the HOME button. Uninstalling undoes all of it (see [Uninstall](#uninstall)). It has been tested on a Xiaomi Mi TV Stick 4K (Android TV 11) and the Android TV emulator; other devices and Android versions may behave differently.
- **Turn debugging off when you're done.** While network debugging is on, any device on your Wi-Fi can ask to connect to the TV. Go to Developer options and switch off USB debugging and network debugging. You only need them again to update or remove Loca from a computer.
- **An AI agent runs real commands on your computer.** Read what it's about to do and approve each step.
- **The phone board** is a small web server on your home network, protected by a 4-digit code shown only on your TV.
- **No warranty, no liability.** You install and use Loca at your own risk. The author is not responsible for any problem, data loss or damage that results. See the [MIT license](LICENSE).
- Loca is an independent project, not affiliated with or endorsed by Xiaomi, Google or any streaming service. Their names and logos belong to their owners.

## Install with Claude

Read [Before you install](#before-you-install) first. The easiest way: let an AI coding agent do it. With [Claude Code](https://claude.com/claude-code) (or another agent that can run commands on your computer), paste this as is:

```text
Clone https://github.com/ayhankorkmaz/loca and install Loca on my Android TV as the home screen, following the CLAUDE.md in that repo. Find the TV on my Wi-Fi yourself and tell me what I need to do on the TV.
```

It finds your TV on the network, downloads the APK, sets up ADB, connects, installs Loca and makes it your home screen. On Android TV 11 and later (the Mi TV Stick 4K included) the TV's own home screen normally keeps the HOME button. Loca doesn't switch it off: a small accessibility service, **Loca: HOME button**, opens Loca when you press HOME. It reads nothing on screen. Remove Loca and the TV is exactly as it was.

1. Turn on developer mode on the TV: **Settings > Device Preferences > About**, press **Build** 7 times, then **Developer options > USB debugging**.
2. Accept the **"Allow USB debugging?"** dialog on the TV when it appears.

Your computer and TV need to be on the same Wi-Fi. A chat-only assistant can't do this: it needs access to your computer's terminal.

## Install by hand

You need a computer with [ADB](https://developer.android.com/tools/releases/platform-tools) and the TV on the same network.

1. On the TV: **Settings > Device Preferences > About**, press **Build** seven times to unlock developer options. Then **Developer options > USB debugging** (and **Network debugging** if your device shows it).
2. Download `Loca.apk` and `install.sh` from [Releases](../../releases/latest) into the same folder, or build the APK yourself (below).
3. Run (from the folder with the APK and `install.sh`):

```bash
bash install.sh 192.168.1.20:5555
```

Use your TV's IP address (Settings > Network). Without an address the script tries to find the device on the network. The script installs the APK, grants calendar and usage permissions, sets Loca as the home app and the screensaver, turns on the **Loca: HOME button** accessibility service, then presses HOME to check that Loca opens. The TV's own home screen stays on. Only on a device where the service can't take over does the script switch that home screen off instead (`--keep-launcher` prevents it); `uninstall.sh` turns it back on.

Accept the "Allow USB debugging?" prompt on the TV the first time.

If the HOME button still opens another launcher (Projectivy, the stock one), disable it:

```bash
bash install.sh 192.168.1.20:5555 --disable com.spocky.projengmenu
```

Use `adb shell cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME` to see which launchers are installed.

Update by running the same command with a newer APK. Plain `adb install` also works, but Android will then ask you to pick a home app again.

## Settings

| Where | What |
| --- | --- |
| TV: ⚙ Settings at the end of the app row | App order and hiding, home-screen cards, name, city, market list, language, units, clock, screensaver, Android TV settings, reset, uninstall |
| Phone: scan the QR on the board card | Notes, name, city, market list, card slogans, backup and restore |

Market list examples: `SP500, NASDAQ, BTC, ETH`, `USD, EUR, ALTIN, BIST100, THYAO`, `AAPL, MSFT, EURUSD=X`. In Turkish, `USD` and `EUR` mean against the lira and a bare stock code is a Borsa Istanbul stock.

## Data sources

All free and keyless. Nothing is sent anywhere else.

- Markets: Yahoo Finance chart endpoint (unofficial, may be delayed). Gram gold = gold futures (GC=F) × USD/TRY ÷ 31.10.
- Weather: [Open-Meteo](https://open-meteo.com). Location: the city you set, otherwise approximate IP location from ipapi.co.
- Paintings: Wikimedia Commons (public domain).
- Calendar and name: the Google account already on the device.

## Build

Requires JDK 17 and the Android SDK.

```bash
./gradlew assembleRelease   # app/build/outputs/apk/release/app-release.apk
```

Without `keystore.properties` the release APK is signed with the debug key, which is fine for sideloading. To sign with your own key, create `keystore.properties` in the project root (it is git-ignored):

```properties
storeFile=loca-release.jks
storePassword=...
keyAlias=loca
keyPassword=...
```

Preview with sample data on an emulator (debug build):

```bash
adb shell am start -n com.ayhankorkmaz.loca/.MainActivity --ez demo true
```

Code map: `ui/HomeScreen.kt` (home), `ui/SettingsScreen.kt` (TV settings), `pano/` (phone board web server), `data/Store.kt` (settings and backup), `data/Strings.kt` (all texts; add a language here), `dream/ArtDream.kt` (screensaver).

## Uninstall

**On the TV:** ⚙ Settings (end of the app row) > **System & backup** > **Uninstall Loca**, then confirm. HOME goes back to the TV's own home screen and the TV is as it was. (On TVs set up with Loca 0.9.1 or older, the TV's own home screen was switched off at install; there you'll see a warning instead of the button. Run `bash install.sh` once to update, or remove Loca with Claude or `uninstall.sh`.)

**With Claude:** paste this into [Claude Code](https://claude.com/claude-code):

```text
Clone https://github.com/ayhankorkmaz/loca and completely remove Loca from my Android TV, following the "Removing Loca" steps in that repo's CLAUDE.md. Find the TV on my Wi-Fi yourself. If a home screen was turned off when Loca was installed, turn it back on, reset the screensaver to the default, then check that HOME opens the TV's own home screen and tell me what you changed.
```

**By hand:** from the folder with `uninstall.sh` (it's in the repo and on the [releases page](../../releases/latest)):

```bash
bash uninstall.sh
```

It finds the TV, resets the screensaver, turns a disabled launcher back on if nothing else would be left, removes Loca and goes home.
Add the address (`bash uninstall.sh 192.168.1.20:5555`) if it can't find the TV, or `--enable PACKAGE` to turn a specific launcher back on.
On Windows: `adb uninstall com.ayhankorkmaz.loca`, plus `adb shell pm enable PACKAGE` for any launcher you disabled.

## License

MIT. Made by [Ayhan Korkmaz](https://x.com/ayhankorkmaz_).
