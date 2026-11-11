#!/bin/bash
# Regenerate the F-Droid phone screenshots from a connected phone.
# Usage: tools/shots.sh [serial]      (needs the debug APK: fixtures are seeded with run-as)
set -euo pipefail
cd "$(dirname "$0")/.."
export PATH="$HOME/.local/platform-tools:$PATH"
D=${1:-$(adb devices | awk '/\tdevice$/{print $1; exit}')}
[ -n "$D" ] || { echo "no device"; exit 1; }
A="adb -s $D"; P=com.vaarta.mobile
OUT=fastlane/metadata/android/en-US/images/phoneScreenshots
SHOT_TMP=/tmp/vaarta-shots; rm -rf "$SHOT_TMP"; mkdir -p "$SHOT_TMP" "$OUT"
shot() { sleep "${2:-2}"; $A exec-out screencap -p > "$SHOT_TMP/$1.png"; echo "  $1"; }
# tap the first node whose text or content-desc matches $1
tapon() {
  $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  local b; b=$($A shell cat /sdcard/ui.xml | grep -oE "(text|content-desc)=\"$1\"[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]\"" | head -1 | grep -oE '[0-9]+' | tail -4 | tr '\n' ' ')
  [ -z "$b" ] && { echo "tapon: '$1' not found" >&2; return 1; }
  set -- $b; $A shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 ))
}
# neutral status bar: no carrier, no notifications, no personal time
demo() {
  $A shell settings put global sysui_demo_allowed 1
  $A shell am broadcast -a com.android.systemui.demo -e command enter >/dev/null
  $A shell am broadcast -a com.android.systemui.demo -e command clock -e hhmm 0930 >/dev/null
  $A shell am broadcast -a com.android.systemui.demo -e command battery -e level 100 -e plugged false >/dev/null
  # mobile data instead of wifi: the emulator's wifi icon carries a "no internet" badge
  $A shell am broadcast -a com.android.systemui.demo -e command network -e wifi hide >/dev/null
  $A shell am broadcast -a com.android.systemui.demo -e command network -e mobile show -e level 4 -e datatype lte >/dev/null
  $A shell am broadcast -a com.android.systemui.demo -e command notifications -e visible false >/dev/null
}
$A install -r app/build/outputs/apk/debug/app-debug.apk >/dev/null
$A shell pm clear $P >/dev/null
$A shell pm grant $P android.permission.RECORD_AUDIO
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell "run-as $P mkdir -p shared_prefs files/meetings"
$A shell "run-as $P sh -c 'cat > shared_prefs/vaarta.xml'" < tools/fixtures/prefs.xml
for f in tools/screenshots/meeting-*.json; do
  $A shell "run-as $P sh -c 'cat > files/meetings/$(basename "$f")'" < "$f"
done
demo
$A shell am start -W -n $P/.MainActivity >/dev/null
echo "shots:"
shot 1_home 3
tapon "Q3 revenue[^\"]*"; shot 2_summary 2
$A shell input swipe 540 1900 540 500 250; $A shell input swipe 540 1900 540 700 250; sleep 1; shot 3_transcript 1
$A shell input keyevent KEYCODE_BACK; sleep 1
tapon "Settings"; sleep 1; tapon "हिन्दी[^\"]*"; shot 4_languages 2
$A shell input keyevent KEYCODE_BACK; sleep 1
tapon "Start recording"; shot 5_recording 7
tapon "Stop and transcribe" || true; sleep 2
$A shell am broadcast -a com.android.systemui.demo -e command exit >/dev/null
cp "$SHOT_TMP"/*.png "$OUT"/
# put the release build back and drop the fixture data
$A install -r app/build/outputs/apk/release/app-release.apk >/dev/null
$A shell pm clear $P >/dev/null
echo "written: $OUT"
ls -l "$OUT"
