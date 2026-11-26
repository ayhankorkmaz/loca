#!/bin/bash
# Installs or updates Loca on an Android TV device (Mi TV Stick, Chromecast with Google TV, Fire TV...) over ADB.
# Usage: bash install.sh [ip:port] [--disable PACKAGE] [--keep-launcher]
#   ./install.sh                         find the device on the network (mDNS) and install
#   ./install.sh 192.168.1.20:5555       use this address
#   ./install.sh --disable com.spocky.projengmenu   also disable another launcher
#   ./install.sh --keep-launcher                    never disable the launcher that holds HOME (Loca may then not open on HOME)
# Note: every (re)install resets Android's default home app; step 5 sets it back.
# On many Android TV 11+ devices (Mi TV Stick 4K included) HOME always opens the stock home screen while it is enabled.
# Step 5 checks what HOME really opens and, if it isn't Loca, disables that launcher. uninstall.sh turns it back on.
set -e
cd "$(dirname "$0")"

STICK=""
DISABLE=""
KEEP=0
while [ $# -gt 0 ]; do
  case "$1" in
    --disable) DISABLE="$2"; shift 2 ;;
    --keep-launcher) KEEP=1; shift ;;
    *) STICK="$1"; shift ;;
  esac
done
if [ -z "$STICK" ]; then
  STICK=$(adb mdns services 2>/dev/null | awk '/_adb._tcp/ {print $NF; exit}')
  [ -z "$STICK" ] && { echo "No device found on the network. Pass the address: ./install.sh 192.168.1.20:5555"; exit 1; }
  echo "Found device: $STICK"
fi

PKG=com.ayhankorkmaz.loca
APK="${APK:-app/build/outputs/apk/release/app-release.apk}"
[ -f "$APK" ] || APK=$(ls Loca.apk Loca-*.apk 2>/dev/null | head -1)
[ -f "$APK" ] || { echo "APK not found. Download Loca.apk from the releases page next to this script, or build it (./gradlew assembleRelease)."; exit 1; }

case "$STICK" in *:*) adb connect "$STICK" >/dev/null ;; esac
A="adb -s $STICK"
$A get-state >/dev/null || { echo "Can't reach $STICK. Is the TV on and is USB/network debugging enabled?"; exit 1; }

echo "1/6 Installing $APK"; $A install -r "$APK"
echo "2/6 Permissions (calendar, profile name, usage stats)"
$A shell pm grant $PKG android.permission.READ_CALENDAR || true
$A shell pm grant $PKG android.permission.READ_CONTACTS || true
$A shell appops set $PKG GET_USAGE_STATS allow || true
echo "3/6 Screensaver"
$A shell settings put secure screensaver_components $PKG/.dream.ArtDream
$A shell settings put secure screensaver_enabled 1
echo "4/6 Optional launcher to disable: ${DISABLE:-none}"
if [ -n "$DISABLE" ]; then
  $A shell pm disable-user --user 0 "$DISABLE" && echo "  disabled (undo: adb shell pm enable $DISABLE)"
fi
echo "5/6 Home app"
set_home() {
  $A shell cmd package set-home-activity $PKG/.MainActivity >/dev/null 2>&1 || true
  $A shell cmd role add-role-holder android.app.role.HOME $PKG >/dev/null 2>&1 || true
}
# Presses HOME and prints the package that comes up.
home_now() {
  $A shell input keyevent HOME; sleep 3
  $A shell dumpsys activity activities | tr -d '\r' | grep -m1 mResumedActivity | grep -o 'u0 [^/ ]*' | cut -d' ' -f2
}
set_home
NOW=$(home_now)
if [ "$NOW" != "$PKG" ] && [ -n "$NOW" ] && [ "$KEEP" = 0 ] && [ "$NOW" != "com.android.tv.settings" ]; then
  echo "  HOME still opens $NOW: this Android TV keeps the HOME button on it while it is enabled."
  $A shell pm disable-user --user 0 "$NOW" >/dev/null && echo "  disabled $NOW so Loca can be the home screen."
  echo "  It comes back when you remove Loca with uninstall.sh (or: adb shell pm enable $NOW)."
  set_home
  NOW=$(home_now)
fi
if [ "$NOW" = "$PKG" ]; then echo "  HOME opens Loca"; else echo "  WARNING: HOME opens ${NOW:-something else}, not Loca."; fi
echo "6/6 Calendar check"
$A shell content query --uri content://com.android.calendar/calendars --projection account_name 2>/dev/null >/dev/null \
  || echo "  No calendar on the device: the calendar card will say so."
$A shell am start -n $PKG/.MainActivity >/dev/null
echo "Done. Press HOME on the remote."
