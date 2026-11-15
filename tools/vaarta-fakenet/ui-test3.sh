#!/bin/bash
# Bar check: the recording bar on Home, light then dark. Runs on laptop WSL. Usage: ui-test3.sh <label>
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
D=/tmp/fakenet; O=$D/out-${1:-ui3}; rm -rf $O; mkdir -p $O; FAIL=0
shot() { sleep "${2:-2}"; $A exec-out screencap -p > $O/"$1".png; }
tapon() {
  local b i
  for i in 1 2 3; do
    $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
    b=$($A shell cat /sdcard/ui.xml | grep -oE "(text|content-desc)=\"$1\"[^>]*bounds=\"\\[[0-9]+,[0-9]+\\]\\[[0-9]+,[0-9]+\\]\"" | head -1 | grep -oE '[0-9]+' | tail -4 | tr '\n' ' ')
    [ -n "$b" ] && { set -- $b; $A shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 )); return 0; }
    sleep 2
  done
  echo "!! tapon FAILED: $1" >&2; FAIL=$((FAIL+1)); return 1
}
state() { for i in 1 2 3; do $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1; $A shell cat /sdcard/ui.xml > $O/"$1".xml && [ -s $O/"$1".xml ] && return 0; sleep 2; done; }

$A install -r $D/app-debug.apk >/dev/null 2>&1 || true
$A shell cmd uimode night no; $A shell am force-stop $P; sleep 2
timeout 40 $A shell am start -W -n $P/.MainActivity >/dev/null; sleep 5
tapon "Start recording"; sleep 4
$A shell input keyevent KEYCODE_BACK; shot 1-bar-light 4; state 1-bar-light
echo "1 bar light: $(grep -oE '(text|content-desc)="[^"]{2,40}"' $O/1-bar-light.xml | sed 's/.*="//;s/"$//' | sort -u | tr '\n' '|')"
$A shell cmd uimode night yes; shot 2-bar-dark 5; state 2-bar-dark
echo "2 bar dark:  $(grep -oE '(text|content-desc)="[^"]{2,40}"' $O/2-bar-dark.xml | sed 's/.*="//;s/"$//' | sort -u | tr '\n' '|')"
$A shell input tap 950 2200; sleep 3
$A shell cmd uimode night no
$A logcat -d -b crash > $O/crash.txt
$A logcat -d '*:E' | grep -i vaarta > $O/errors.txt || true
echo "done: tap failures $FAIL, crash lines $(grep -c . $O/crash.txt), vaarta errors $(grep -c . $O/errors.txt)"
