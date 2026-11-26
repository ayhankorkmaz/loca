# Loca: guide for AI coding agents

Loca is an Android TV home screen (launcher). Package `com.ayhankorkmaz.loca`, Kotlin + Jetpack Compose for TV.
Most people opening this repo with an agent want one thing: **install Loca on their TV**. Follow the steps below.
The user's prompt usually has no IP address or device details on purpose: find the TV yourself, ask only when you can't.
Talk to the user in their language. Keep it short: they are probably holding a TV remote.
Start by telling them, in two or three lines, the two things they'll do on the TV (developer mode, accepting the dialog), then begin.

## Installing Loca on the user's TV

### What only the user can do (ask for these, you can't do them)
1. On the TV: Settings > Device Preferences > About, press **Build** 7 times. Then Settings > Device Preferences >
   Developer options > turn on **USB debugging** (and **Network debugging** / **Wireless debugging** if the device has it).
   Menu names differ slightly between devices (Mi TV Stick, Chromecast with Google TV, Fire TV, Sony/TCL TVs).
2. Only if you can't find the TV on the network: read you its IP address (Settings > Network & Internet > the Wi-Fi network,
   or Developer options > Wireless debugging on newer Google TV).
3. Accept the **"Allow USB debugging?"** dialog on the TV when you first connect. Suggest ticking "Always allow from this computer".

The computer and the TV must be on the same network.

### Steps for you
1. **ADB.** Check `adb version`. If missing, install it with the user's OK:
   macOS `brew install android-platform-tools`; Windows `winget install Google.PlatformTools`;
   Linux the distro package (`android-tools-adb` / `android-tools`) or Google's platform-tools zip.
2. **APK.** Download the latest release asset, don't build unless the user asks:
   `curl -LO https://github.com/ayhankorkmaz/loca/releases/latest/download/Loca.apk`
   (every release also has a versioned copy, `Loca-x.y.z.apk`). Also fetch the installer next to it:
   `curl -LO https://raw.githubusercontent.com/ayhankorkmaz/loca/main/install.sh` (or work inside a clone of this repo).
3. **Find the TV.** Don't ask for the IP first. In order:
   - `adb devices`: maybe it's already connected (USB or earlier session).
   - `adb mdns services`: Android TV with network debugging on usually announces itself (`_adb._tcp` or `_adb-tls-connect._tcp`).
   - Scan the computer's own subnet for port 5555, quickly and only the local /24 (e.g. `nc -z -G 1 <ip> 5555` on macOS,
     `Test-NetConnection <ip> -Port 5555` on Windows, in parallel). Tell the user you're looking for the TV on their Wi-Fi.
   - Still nothing: ask the user for the IP shown on the TV (see above).
   If you find more than one device, show the model (`adb -s <addr> shell getprop ro.product.model`) and ask which one.
   The address can change after a router restart; next time, search again rather than reusing an old IP.
4. **Connect.** `adb connect <ip>:5555`.
   - `unauthorized`: ask the user to accept the dialog on the TV, then `adb disconnect` and connect again.
   - `connection refused` / timeout: debugging is off, wrong IP, or the device uses Wireless debugging with a pairing code
     (Android 11+ Google TV): ask for the pairing port and code shown on the TV and run `adb pair <ip>:<port> <code>`, then connect to the port shown under "IP address & Port".
5. **Install.** On macOS/Linux run `bash install.sh <ip>:5555` from the folder holding the APK.
   On Windows (or if bash isn't available) run the same steps by hand:
   ```
   adb -s <ip>:5555 install -r Loca.apk
   adb -s <ip>:5555 shell pm grant com.ayhankorkmaz.loca android.permission.READ_CALENDAR
   adb -s <ip>:5555 shell pm grant com.ayhankorkmaz.loca android.permission.READ_CONTACTS
   adb -s <ip>:5555 shell appops set com.ayhankorkmaz.loca GET_USAGE_STATS allow
   adb -s <ip>:5555 shell settings put secure screensaver_components com.ayhankorkmaz.loca/.dream.ArtDream
   adb -s <ip>:5555 shell settings put secure screensaver_enabled 1
   adb -s <ip>:5555 shell cmd package set-home-activity com.ayhankorkmaz.loca/.MainActivity
   adb -s <ip>:5555 shell am start -n com.ayhankorkmaz.loca/.MainActivity
   ```
   Some of these may fail on some devices (for example `appops` or the screensaver on Fire TV). Loca still works; tell the user what didn't apply.
6. **Check.** Ask the user to press HOME. You can also look yourself: `adb -s <ip>:5555 exec-out screencap -p > loca.png`.
7. **HOME still opens the old launcher?** List launchers:
   `adb shell cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME`.
   Only with the user's OK, disable the one that keeps taking over: `adb shell pm disable-user --user 0 <package>`.
   Tell them how to undo it: `adb shell pm enable <package>`. Never uninstall system packages, and never disable
   the stock launcher if Loca isn't set and working yet.
8. **Tell the user what's next:** ⚙ Settings is at the end of the app row (order, hide apps, cards, language, screensaver; System & backup has Android's own TV settings, since many remotes have no settings button);
   the QR on the Board card opens the phone page for notes and backup. The name shown on screen can be set by
   pressing OK on the greeting line.

### Updating
Same install steps with the newer APK. `adb install -r` resets the default home app on some devices; run the `set-home-activity` line again.

## Removing Loca

The user wants their TV back the way it was. Loca's settings and notes live inside the app and go away with it; nothing is stored elsewhere.
On macOS/Linux, `bash uninstall.sh [ip:port]` does steps 3 to 6 below; still do steps 1, 2 and 7 yourself.
On Windows, or to understand what happens, do them by hand:

1. **Find and connect to the TV** exactly as in "Find the TV" and "Connect" above. If debugging was turned off after installing, ask the user to turn it back on.
2. **Check Loca is there:** `adb shell pm list packages com.ayhankorkmaz.loca`. If it isn't, still do steps 3 to 6 and say so.
3. **Screensaver:** if `adb shell settings get secure screensaver_components` mentions `com.ayhankorkmaz.loca`, run
   `adb shell settings delete secure screensaver_components` (the device goes back to its default screensaver).
4. **Home screens that were turned off.** List disabled packages: `adb shell pm list packages -d`, and for each one check whether it
   is a home screen: `adb shell dumpsys package <pkg> | grep android.intent.category.HOME`. Common ones: `com.google.android.tvlauncher`
   (Android TV), `com.google.android.apps.tv.launcherx` (Google TV), `com.spocky.projengmenu` (Projectivy), `com.amazon.tv.launcher` (Fire TV).
   Also list enabled home screens: `adb shell cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME`
   (ignore `com.android.tv.settings` / `com.android.settings`, those are fallbacks).
   - If no home screen other than Loca would be left: re-enable the disabled ones with `adb shell pm enable <pkg>`, without asking: otherwise the TV has no home screen.
   - If another one is already enabled: show the user the disabled list and ask whether to turn any back on. The user may have disabled one on purpose.
   Never uninstall or disable system packages while removing Loca.
5. **Uninstall:** `adb uninstall com.ayhankorkmaz.loca`.
6. **Go home:** `adb shell input keyevent HOME`. If the TV shows a "choose home app" dialog, tell the user to pick one with the remote.
7. **Verify and report:** `adb shell dumpsys activity activities | grep mResumedActivity` should show the TV's own launcher (or take a screenshot with
   `adb exec-out screencap -p > home.png`). Tell the user what you changed (screensaver reset, which launchers re-enabled, Loca removed) and that they can
   turn off USB/network debugging in Developer options now. Then `adb disconnect`.

Without a computer the user can remove it on the TV: ⚙ Settings (end of Loca's app row) > System & backup > Uninstall Loca. Loca hides that button and shows a warning when it is the only home screen left; then steps 4 to 6 from a computer are needed.

## Working on the code

- Build: JDK 17 + Android SDK, `./gradlew assembleRelease`. Debug preview with sample data:
  `adb shell am start -n com.ayhankorkmaz.loca/.MainActivity --ez demo true` (debug build only).
- Map: `ui/HomeScreen.kt` home, `ui/SettingsScreen.kt` TV settings, `pano/` phone web page (NanoHTTPD, home network only, code-protected),
  `data/Store.kt` settings model + JSON backup, `data/Strings.kt` every visible text (Turkish + English; add a language here),
  `data/AppsRepo.kt` app list, ordering, Xiaomi system apps filter, `dream/ArtDream.kt` screensaver.
- Everything is navigated with a D-pad remote: every new control must be focusable and reachable with arrows + OK, and Back must close what it opened.
- Data sources are keyless (Yahoo Finance chart endpoint, Open-Meteo, ipapi.co, Wikimedia Commons). Don't add accounts, API keys or analytics.
