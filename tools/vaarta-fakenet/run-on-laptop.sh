#!/bin/bash
# Runs on laptop WSL. Usage: run-on-laptop.sh <label> <out_lang: english|meeting>  (fake server must be up)
. ~/opt/android-env.sh; A="adb -s emulator-5554"; P=com.vaarta.mobile
L=${1:-run}; OUT=${2:-english}; D=/tmp/fakenet; O=/tmp/fakenet/out-$L; rm -rf $O; mkdir -p $O
shot() { sleep "${2:-2}"; $A exec-out screencap -p > $O/$1.png; }
tapon() {
  $A shell uiautomator dump /sdcard/ui.xml >/dev/null 2>&1
  local b; b=$($A shell cat /sdcard/ui.xml | grep -oE "(text|content-desc)=\"$1\"[^>]*bounds=\"\[[0-9]+,[0-9]+\]\[[0-9]+,[0-9]+\]\"" | head -1 | grep -oE '[0-9]+' | tail -4 | tr '\n' ' ')
  [ -z "$b" ] && { echo "tapon: '$1' not found" >&2; return 1; }
  set -- $b; $A shell input tap $(( ($1+$3)/2 )) $(( ($2+$4)/2 ))
}
$A root >/dev/null 2>&1; sleep 2
# send app traffic on :443 to the fake server on the host (10.0.2.2)
$A shell iptables -t nat -F OUTPUT
$A shell iptables -t nat -A OUTPUT -p tcp --dport 443 -j DNAT --to-destination 10.0.2.2:8443 || echo "IPTABLES FAILED"
$A shell iptables -t nat -S OUTPUT
$A install -r $D/app-debug.apk >/dev/null 2>&1 || { $A uninstall $P >/dev/null; $A install $D/app-debug.apk >/dev/null; }
$A shell pm clear $P >/dev/null
$A shell pm grant $P android.permission.RECORD_AUDIO
$A shell pm grant $P android.permission.POST_NOTIFICATIONS 2>/dev/null || true
$A shell cmd uimode night no
timeout 40 $A shell am start -W -n $P/.MainActivity >/dev/null; sleep 2; $A shell am force-stop $P
cat > /tmp/prefs-fake.xml <<E
<?xml version='1.0' encoding='utf-8' standalone='yes' ?>
<map>
    <string name="api_key">fake-key-123</string>
    <string name="lang">hi-IN</string>
    <string name="out_lang">$OUT</string>
</map>
E
$A shell "run-as $P sh -c 'cat > shared_prefs/vaarta.xml'" < /tmp/prefs-fake.xml
$A logcat -c
: > /tmp/fake.log
timeout 40 $A shell am start -W -n $P/.MainActivity >/dev/null; shot 1-home 3
tapon "Start recording" ; shot 2-recording-early 6
sleep 8; shot 3-recording-live 1        # finals arrive after ~2 s of audio
tapon "Stop and transcribe"; shot 4-after-stop 3
# wait for the pipeline: up to 90 s for the summary call to hit the server
for i in $(seq 1 45); do grep -q '"kind": "summary"' /tmp/fake.log && break; sleep 2; done
sleep 6; shot 5-home-done 1
$A shell "run-as $P ls -l files/spool" > $O/spool.txt 2>&1
$A shell "run-as $P sh -c 'cat files/meetings/*.json'" > $O/meeting.json 2>&1
tapon "Meeting [^\"]*" ; shot 6-detail 3
$A shell input swipe 540 1800 540 600 300; shot 7-detail-scrolled 1
$A logcat -d -b crash > $O/crash.txt
$A logcat -d '*:E' | grep -i vaarta > $O/errors.txt || true
cp /tmp/fake.log $O/fake.log
$A shell iptables -t nat -F OUTPUT
echo done
