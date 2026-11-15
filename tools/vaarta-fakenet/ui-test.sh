#!/bin/bash
# Drive the new flow on the emulator against the fake Gemini server. Runs on laptop WSL.
# Needs: /tmp/fakenet/{app-debug.apk,fake_gemini.py,cert.pem,key.pem}, the fake server up on :8443,
# and the fixture JSONs in /tmp/fakenet/. Usage: ui-test.sh <label>
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
L=${1:-ui}; D=/tmp/fakenet; O=/tmp/fakenet/out-$L; rm -rf $O; mkdir -p $O
FAIL=0
shot() { sleep "${2:-2}"; $A exec-out screencap -p > $O/"$1".png; }
# uiautomator flake: a tap that finds nothing leaves the previous screen under the new name, so retry
# and shout when it finds nothing at all.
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
# what the dump says is on screen, for the log
seen() { grep -oE '(text|content-desc)="[^"]{2,40}"' $O/"$1".xml | sed 's/.*="//;s/"$//' | sort -u | tr '\n' '|'; }

$A root >/dev/null 2>&1; sleep 2
$A shell iptables -t nat -F OUTPUT
$A shell iptables -t nat -A OUTPUT -p tcp --dport 443 -j DNAT --to-destination 10.0.2.2:8443 || echo "!! IPTABLES FAILED"
$A install -r $D/app-debug.apk >/dev/null 2>&1 || { $A uninstall $P >/dev/null; $A install $D/app-debug.apk >/dev/null; }
$A shell pm clear $P >/dev/null
$A shell pm grant $P android.permission.RECORD_AUDIO
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell cmd uimode night no
$A shell "run-as $P mkdir -p shared_prefs files/meetings"
cat > $O/prefs.xml <<E
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="api_key">fake-key-123</string>
    <string name="lang">hi-IN</string>
    <string name="out_lang">meeting</string>
</map>
E
$A shell "run-as $P sh -c 'cat > shared_prefs/vaarta.xml'" < $O/prefs.xml
for f in $D/meeting-*.json; do $A shell "run-as $P sh -c 'cat > files/meetings/$(basename "$f")'" < "$f"; done
$A logcat -c; : > /tmp/fake.log
timeout 40 $A shell am start -W -n $P/.MainActivity >/dev/null; shot 1-home 5; state 1-home
echo "1 home:      $(seen 1-home)"

echo "--- start recording ---"
tapon "Start recording"; shot 2-live-log 8; state 2-live-log
echo "2 log:       $(seen 2-live-log)"
sleep 6; shot 3-live-log-later 1

echo "--- leave the log while the mic is on ---"
$A shell input keyevent KEYCODE_BACK; shot 4-home-while-recording 4; state 4-home-while-recording
echo "4 home rec:  $(seen 4-home-while-recording)"
tapon "Q3 review"; shot 5-detail-while-recording 4; state 5-detail-while-recording
echo "5 detail:    $(seen 5-detail-while-recording)"
$A shell input keyevent KEYCODE_BACK; sleep 2
tapon "Settings"; shot 6-settings-while-recording 4; state 6-settings-while-recording
echo "6 settings:  $(seen 6-settings-while-recording)"
$A shell input keyevent KEYCODE_BACK; sleep 2

echo "--- stop from the bar ---"
tapon "Stop recording"; shot 7-after-stop 4; state 7-after-stop
echo "7 after stop:$(seen 7-after-stop)"
for i in $(seq 1 45); do grep -q 'summary' /tmp/fake.log && break; sleep 2; done
sleep 8; shot 8-home-after-summary 1; state 8-home-after-summary
echo "8 home:      $(seen 8-home-after-summary)"
$A shell "run-as $P sh -c 'ls -l files/meetings'" > $O/files.txt 2>&1
$A shell "run-as $P sh -c 'cat files/meetings/*.json'" > $O/meetings.json 2>&1

echo "--- the saved meeting ---"
tapon "Meeting [^\"]*"; shot 9-detail 4; state 9-detail
echo "9 detail:    $(seen 9-detail)"
tapon "View transcript"; shot 10-transcript 3; state 10-transcript
echo "10 transcript:$(seen 10-transcript)"
$A shell input keyevent KEYCODE_BACK; sleep 2
$A shell input keyevent KEYCODE_BACK; sleep 2

echo "--- dark theme ---"
$A shell cmd uimode night yes; sleep 4; shot 11-home-dark 3; state 11-home-dark
tapon "Meeting [^\"]*"; shot 12-detail-dark 4; state 12-detail-dark
echo "12 dark:     $(seen 12-detail-dark)"
$A shell cmd uimode night no
$A logcat -d -b crash > $O/crash.txt
$A logcat -d '*:E' | grep -i vaarta > $O/errors.txt || true
cp /tmp/fake.log $O/fake.log
$A shell iptables -t nat -F OUTPUT
echo "done: $(ls $O/*.png | wc -l) shots, tap failures $FAIL, crash lines $(grep -c . $O/crash.txt), vaarta errors $(grep -c . $O/errors.txt)"
