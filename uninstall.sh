#!/bin/bash
# Removes Loca from an Android TV device over ADB and hands the TV back to a working home screen.
# Usage: bash uninstall.sh [ip:port] [--enable PACKAGE]
#   bash uninstall.sh                         find the device on the network and remove Loca
#   bash uninstall.sh 192.168.1.20:5555       use this address
#   bash uninstall.sh --enable com.google.android.tvlauncher   also turn a launcher back on that was disabled at install time
# Loca's own settings and notes are stored inside the app and are deleted with it.
set -e
cd "$(dirname "$0")"

STICK=""
ENABLE=""
while [ $# -gt 0 ]; do
  case "$1" in
    --enable) ENABLE="$2"; shift 2 ;;
    *) STICK="$1"; shift ;;
  esac
done
if [ -z "$STICK" ]; then
  STICK=$(adb mdns services 2>/dev/null | awk '/_adb._tcp/ {print $NF; exit}')
  [ -z "$STICK" ] && { echo "No device found on the network. Pass the address: bash uninstall.sh 192.168.1.20:5555"; exit 1; }
  echo "Found device: $STICK"
fi

PKG=com.ayhankorkmaz.loca
case "$STICK" in *:*) adb connect "$STICK" >/dev/null ;; esac
A="adb -s $STICK"
$A get-state >/dev/null || { echo "Can't reach $STICK. Is the TV on and is debugging enabled?"; exit 1; }
sh() { $A shell "$@" | tr -d '\r'; }

# Home screens other than Loca (and the Settings fallback) that are currently enabled.
other_homes() {
  sh cmd package query-activities -a android.intent.action.MAIN -c android.intent.category.HOME \
    | grep -o 'packageName=[^ ]*' | cut -d= -f2 | sort -u \
    | grep -v -e "^$PKG\$" -e '^com.android.settings$' -e '^com.android.tv.settings$' || true
}
# Disabled packages that can act as a home screen (likely turned off when Loca was installed).
disabled_homes() {
  for p in $(sh pm list packages -d | sed 's/^package://'); do
    if sh dumpsys package "$p" | grep -q 'android.intent.category.HOME'; then echo "$p"; fi
  done
}

echo "1/5 Checking Loca"
if sh pm list packages "$PKG" | grep -qx "package:$PKG"; then INSTALLED=1; else INSTALLED=0; echo "  Loca is not installed; checking the home screen anyway."; fi

echo "2/5 Screensaver"
if sh settings get secure screensaver_components | grep -q "$PKG"; then
  sh settings delete secure screensaver_components >/dev/null && echo "  reset to the device default"
else
  echo "  not Loca's, left as is"
fi

echo "   HOME button service"
CUR=$(sh settings get secure enabled_accessibility_services)
NEW=$(echo "$CUR" | tr ':' '\n' | grep -v "^$PKG/" | paste -sd: -)
if [ "$NEW" != "$CUR" ]; then
  if [ -z "$NEW" ]; then sh settings delete secure enabled_accessibility_services >/dev/null; else sh settings put secure enabled_accessibility_services "$NEW"; fi
  echo "  removed from accessibility services"
fi

echo "3/5 Other home screens"
if [ -n "$ENABLE" ]; then
  sh pm enable "$ENABLE" && echo "  enabled $ENABLE"
fi
OTHERS=$(other_homes)
DISABLED=$(disabled_homes)
if [ -n "$OTHERS" ]; then
  echo "  available after removal: $(echo $OTHERS)"
  [ -n "$DISABLED" ] && echo "  still disabled (enable with --enable PACKAGE if you want them back): $(echo $DISABLED)"
elif [ -n "$DISABLED" ]; then
  # Nothing else would be left to show on HOME: turn the disabled launchers back on.
  for p in $DISABLED; do sh pm enable "$p" >/dev/null && echo "  re-enabled $p (otherwise the TV would have no home screen)"; done
else
  echo "  WARNING: no other home screen found. The device will fall back to its own; if HOME shows a blank screen, reinstall the stock launcher."
fi

echo "4/5 Removing Loca"
[ "$INSTALLED" = 1 ] && $A uninstall "$PKG"

echo "5/5 Back to the home screen"
sh input keyevent HOME
echo "Done. If the TV asks which home app to use, pick one with the remote."
echo "You can now turn off USB/network debugging in Developer options if you like."
