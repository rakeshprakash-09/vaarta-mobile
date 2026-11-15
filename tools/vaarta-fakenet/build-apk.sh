#!/bin/bash
# Build a throwaway debug APK that trusts the fake CA. Repo stays clean. Usage: build-apk.sh [repo]  (default ~/work/vaarta-android)
set -e; R=${1:-$HOME/work/vaarta-android}; K=$(cd $(dirname $0) && pwd); W=$(mktemp -d); cd $W
openssl req -x509 -newkey rsa:2048 -nodes -days 30 -keyout $K/key.pem -out $K/cert.pem -subj "/CN=generativelanguage.googleapis.com" \
  -addext "subjectAltName=DNS:generativelanguage.googleapis.com" -addext "basicConstraints=critical,CA:TRUE" 2>/dev/null
rsync -a --exclude .git --exclude build --exclude .gradle $R/ app-copy/; D=app-copy/app/src/debug; mkdir -p $D/res/xml $D/res/raw
cp $K/cert.pem $D/res/raw/fake_ca.pem
printf '<manifest xmlns:android="http://schemas.android.com/apk/res/android"><application android:networkSecurityConfig="@xml/nsc"/></manifest>' > $D/AndroidManifest.xml
printf '<network-security-config><base-config><trust-anchors><certificates src="system"/><certificates src="@raw/fake_ca"/></trust-anchors></base-config></network-security-config>' > $D/res/xml/nsc.xml
cd app-copy; export JAVA_HOME=$HOME/opt/jdk17 PATH=$HOME/opt/jdk17/bin:$PATH ANDROID_HOME=$HOME/opt/android-sdk
./gradlew --offline assembleDebug -q; cp app/build/outputs/apk/debug/app-debug.apk $K/app-debug.apk; echo $K/app-debug.apk
