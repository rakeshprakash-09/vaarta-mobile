#!/bin/bash
# Smoke-test a Vaarta debug APK on the headless emulator in laptop WSL.
# Usage: tools/emu-check.sh [apk]   -> screenshots + crash log in /tmp/emu-shots/
# Needs: ssh laptop-wsl, ~/opt/emu-up.sh there (boots AVD "vaarta", 1080x2340 @450dpi).
# Debug APK only: fixtures are seeded with run-as, which release builds refuse.
set -euo pipefail
D=$(dirname "$0")
APK=${1:-$D/../app/build/outputs/apk/debug/app-debug.apk}
OUT=/tmp/emu-shots; mkdir -p "$OUT"; rm -f "$OUT"/*

ssh laptop-wsl '~/opt/emu-up.sh' </dev/null
scp -q "$APK" laptop-wsl:/tmp/app-debug.apk
scp -q "$D"/fixtures/* "$D"/emu-remote.sh laptop-wsl:/tmp/
# stdin from /dev/null: adb reads stdin and would swallow a piped script
ssh laptop-wsl 'bash /tmp/emu-remote.sh' </dev/null
scp -q "laptop-wsl:/tmp/emu-*" "$OUT"/
echo "crash lines: $(grep -c . "$OUT/emu-crash.txt" || true) · vaarta errors: $(grep -c . "$OUT/emu-errors.txt" || true)"
ls "$OUT"
