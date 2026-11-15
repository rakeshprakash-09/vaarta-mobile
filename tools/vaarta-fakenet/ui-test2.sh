#!/bin/bash
# Focused pass: open a fixture meeting, both share sheets, dark theme. Runs on laptop WSL.
# Needs the fixtures seeded as <id>.json (Store.get reads "$id.json"). Usage: ui-test2.sh <label>
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
D=/tmp/fakenet; O=$D/out-${1:-ui2}; rm -rf $O; mkdir -p $O; FAIL=0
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
seen() { grep -oE '(text|content-desc)="[^"]{2,60}"' $O/"$1".xml | sed 's/.*="//;s/"$//' | sort -u | tr '\n' '|'; }

$A shell cmd uimode night no
# the fixtures must sit at <id>.json, not their repo filenames
$A shell "run-as $P sh -c 'rm -f files/meetings/meeting-*.json; for f in files/meetings/shot-*.json; do :; done'"
for f in $D/meeting-*.json; do
  id=$(python3 -c "import json;print(json.load(open('$f'))['id'])")
  $A shell "run-as $P sh -c 'cat > files/meetings/$id.json'" < "$f"
done
$A shell "run-as $P sh -c 'ls files/meetings'"

$A shell am force-stop $P; sleep 2
timeout 40 $A shell am start -W -n $P/.MainActivity >/dev/null; shot 1-home 5; state 1-home
echo "1 home:      $(seen 1-home)"

echo "--- a fixture meeting opens ---"
tapon "Q3 review"; shot 2-fixture-detail 4; state 2-fixture-detail
echo "2 detail:    $(seen 2-fixture-detail)"

echo "--- share: summary sheet ---"
tapon "Share summary"; shot 3-share-summary 4; state 3-share-summary
echo "3 share-sum: $(seen 3-share-summary)"
$A shell input keyevent KEYCODE_BACK; sleep 2

echo "--- share: transcript sheet ---"
tapon "View transcript"; sleep 2
tapon "Share transcript"; shot 4-share-transcript 4; state 4-share-transcript
echo "4 share-tr:  $(seen 4-share-transcript)"
$A shell input keyevent KEYCODE_BACK; sleep 3
$A shell input keyevent KEYCODE_BACK; sleep 3
state 5-back-home; echo "5 home:      $(seen 5-back-home)"

echo "--- dark theme ---"
$A shell cmd uimode night yes; sleep 5; shot 6-home-dark 3; state 6-home-dark
tapon "Q3 review"; shot 7-detail-dark 4; state 7-detail-dark
echo "7 dark:      $(seen 7-detail-dark)"
$A shell input keyevent KEYCODE_BACK; sleep 2
$A shell cmd uimode night no
$A logcat -d -b crash > $O/crash.txt
$A logcat -d '*:E' | grep -i vaarta > $O/errors.txt || true
echo "done: $(ls $O/*.png | wc -l) shots, tap failures $FAIL, crash lines $(grep -c . $O/crash.txt), vaarta errors $(grep -c . $O/errors.txt)"
