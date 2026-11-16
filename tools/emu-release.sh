#!/bin/bash
# Smoke-test a signed RELEASE apk on the headless emulator in laptop WSL.
# Usage: tools/emu-release.sh [apk]   -> /tmp/rel-*.png, /tmp/rel-crash.txt, /tmp/rel-errors.txt
# Launch and navigation only: a release build refuses `run-as`, so no fixture can be seeded.
# Needs: ssh laptop-wsl, ~/opt/emu-up.sh there (boots AVD "vaarta", 1080x2340 @450dpi).
set -euo pipefail
D=$(dirname "$0")
APK=${1:-$D/../app/build/outputs/apk/release/app-release.apk}
OUT=/tmp/emu-shots; mkdir -p "$OUT"

if [ -x ~/opt/emu-up.sh ]; then
  ~/opt/emu-up.sh; cp "$APK" /tmp/vaarta-release.apk; REMOTE=""
else
  ssh laptop-wsl '~/opt/emu-up.sh' </dev/null
  scp -q "$APK" laptop-wsl:/tmp/vaarta-release.apk; REMOTE="laptop-wsl"
fi

read -r -d '' SCRIPT <<'EOS' || true
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
$A wait-for-device
demo() { $A shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
$A shell settings put global sysui_demo_allowed 1
demo enter; demo clock -e hhmm 0930; demo battery -e level 100 -e plugged false
demo network -e wifi hide; demo network -e mobile show -e level 4 -e datatype lte; demo notifications -e visible false
$A shell cmd uimode night no
$A uninstall $P >/dev/null 2>&1          # a release build cannot install over a debug-signed one
$A install /tmp/vaarta-release.apk 2>&1 | tail -2
$A logcat -c
$A shell pm grant $P android.permission.RECORD_AUDIO
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell am start -W -n $P/.MainActivity 2>&1 | grep -E "TotalTime|Error|Warning"
sleep 4; $A exec-out screencap -p > /tmp/rel-1-home.png
B=""
for i in 1 2 3; do
  $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  B=$($A shell cat /sdcard/ui.xml | grep -oE 'content-desc="Settings"[^>]*bounds="\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]"' | head -1 | grep -oE '[0-9]+' | tail -4 | tr '\n' ' ')
  [ -n "$B" ] && break
  sleep 2
done
if [ -n "$B" ]; then set -- $B; $A shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); sleep 3
  $A exec-out screencap -p > /tmp/rel-2-settings.png
else echo "settings tap: not found" >&2; fi
$A logcat -d -b crash > /tmp/rel-crash.txt
$A logcat -d '*:E' | grep -i vaarta > /tmp/rel-errors.txt || true
echo "crash lines: $(grep -c . /tmp/rel-crash.txt)"
echo "vaarta E lines: $(grep -c . /tmp/rel-errors.txt)"
$A shell dumpsys package $P | grep -E "versionName=|versionCode=" | head -2
EOS

if [ -n "$REMOTE" ]; then
  printf '%s\n' "$SCRIPT" > /tmp/emu-release-remote.sh
  scp -q /tmp/emu-release-remote.sh "$REMOTE:/tmp/"
  ssh "$REMOTE" 'bash /tmp/emu-release-remote.sh' </dev/null
  scp -q "$REMOTE:/tmp/rel-*.png" "$REMOTE:/tmp/rel-*.txt" "$OUT"/
else
  printf '%s\n' "$SCRIPT" > /tmp/emu-release-remote.sh
  bash /tmp/emu-release-remote.sh </dev/null
  cp /tmp/rel-*.png /tmp/rel-*.txt "$OUT"/
fi
ls "$OUT"/rel-*
