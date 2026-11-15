#!/bin/bash
# Runs on laptop WSL (copied there by emu-check.sh). Drives every screen and captures evidence.
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
shot() { sleep "${2:-3}"; $A exec-out screencap -p > /tmp/emu-$1.png; }
# tap the centre of the first node whose text or content-desc matches $1 (survives layout changes)
# uiautomator dump flakes ("UiAutomationService already registered"); retry, or the shot is of
# whatever was on screen, not the screen the name claims.
tapon() {
  local b i
  for i in 1 2 3; do
    $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    b=$($A shell cat /sdcard/ui.xml | grep -oE "(text|content-desc)=\"$1\"[^>]*bounds=\"\\[[0-9]+,[0-9]+\\]\\[[0-9]+,[0-9]+\\]\"" | head -1 | grep -oE '[0-9]+' | tail -4 | tr '\n' ' ')
    [ -n "$b" ] && { set -- $b; $A shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); return 0; }
    sleep 2
  done
  echo "tapon: '$1' not found" >&2; return 1
}
rm -f /tmp/emu-*.png
# neutral status bar for README shots: 9:30, full battery, LTE, no notifications
$A shell settings put global sysui_demo_allowed 1
demo() { $A shell am broadcast -a com.android.systemui.demo -e command "$@" >/dev/null; }
demoon() {
  demo enter; demo clock -e hhmm 0930; demo battery -e level 100 -e plugged false
  demo network -e wifi hide; demo network -e mobile show -e level 4 -e datatype lte; demo notifications -e visible false
}
demoon
$A shell cmd uimode night no
# a build signed with another machine's debug key cannot update in place: reinstall
$A install -r /tmp/app-debug.apk >/dev/null 2>&1 || { $A uninstall $P >/dev/null; $A install /tmp/app-debug.apk >/dev/null; }
$A logcat -c
$A shell pm clear $P >/dev/null
$A shell pm grant $P android.permission.RECORD_AUDIO
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell am start -W -n $P/.MainActivity >/dev/null; shot 1-empty
$A shell am force-stop $P
$A shell "run-as $P mkdir -p shared_prefs files/meetings"
$A shell "run-as $P sh -c 'cat > shared_prefs/vaarta.xml'" < /tmp/prefs.xml
for f in /tmp/fixture-*.json; do $A shell "run-as $P sh -c 'cat > files/meetings/$(basename "$f")'" < "$f"; done
$A shell am start -W -n $P/.MainActivity >/dev/null; shot 2-home
tapon "Collapse Finance"; shot 2b-home-collapsed 2
tapon "Expand Finance"; sleep 1
tapon "Q3 revenue[^\"]*"; shot 3-detail
tapon "View transcript"; shot 3a-transcript 2    # the record is collapsed by default
tapon "Finance"; shot 3b-group-picker          # group picker from the detail page
$A shell input keyevent KEYCODE_BACK; sleep 1
$A shell input keyevent KEYCODE_BACK; sleep 1
tapon "Edit"; shot 3c-groups                   # manage groups from the chip row
tapon "Done"; sleep 1
tapon "Settings"; shot 4-settings
$A shell input keyevent KEYCODE_BACK; sleep 1
tapon "Start recording"; shot 5-record 20   # long enough for the socket error to surface
tapon "Stop and transcribe"; sleep 4
echo "spool after stop:"; $A shell "run-as $P ls -l files/spool"
$A shell settings put system font_scale 1.3
$A shell am force-stop $P; $A shell am start -W -n $P/.MainActivity >/dev/null; shot 6-home-130pct
$A shell settings put system font_scale 1.0
# dark theme follows the system setting
$A shell cmd uimode night yes; sleep 2; demoon   # the theme switch restarts SystemUI's demo mode
$A shell am force-stop $P; $A shell am start -W -n $P/.MainActivity >/dev/null; shot 7-home-dark
tapon "Q3 revenue[^\"]*"; shot 8-detail-dark
tapon "View transcript"; shot 8a-transcript-dark 2
$A shell cmd uimode night no
demo exit
$A logcat -d -b crash > /tmp/emu-crash.txt
$A logcat -d '*:E' | grep -i vaarta > /tmp/emu-errors.txt || true
