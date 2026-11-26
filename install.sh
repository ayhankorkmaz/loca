#!/bin/bash
# Installs or updates Loca on an Android TV device (Mi TV Stick, Chromecast with Google TV, Fire TV...) over ADB.
# Usage: ./install.sh [ip:port] [--disable PACKAGE]
#   ./install.sh                         find the device on the network (mDNS) and install
#   ./install.sh 192.168.1.20:5555       use this address
#   ./install.sh --disable com.spocky.projengmenu   also disable another launcher that keeps grabbing HOME
# Note: every (re)install resets Android's default home app; step 5 sets it back.
set -e
cd "$(dirname "$0")"

STICK=""
DISABLE=""
while [ $# -gt 0 ]; do
  case "$1" in
    --disable) DISABLE="$2"; shift 2 ;;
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
$A shell cmd package set-home-activity $PKG/.MainActivity || true
echo "6/6 Calendar check"
$A shell content query --uri content://com.android.calendar/calendars --projection account_name 2>/dev/null >/dev/null \
  || echo "  No calendar on the device: the calendar card will say so."
$A shell am start -n $PKG/.MainActivity >/dev/null
echo "Done. Press HOME on the remote."
