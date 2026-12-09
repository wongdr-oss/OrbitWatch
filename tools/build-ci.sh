#!/bin/bash
# CI build: aapt2 -> javac -> d8 -> zipalign -> apksigner (debug key)
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
APP="$ROOT/app"
OUT="$ROOT/out"
BT="$(ls -d "$ANDROID_HOME"/build-tools/*/ | sort -V | tail -1)"
ANDROID_JAR="$(ls "$ANDROID_HOME"/platforms/android-*/android.jar | sort -V | tail -1)"
rm -rf "$OUT" && mkdir -p "$OUT/classes" "$OUT/dex"

"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/compiled_res.zip"
"$BT/aapt2" link -o "$OUT/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  -A "$APP/assets" \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 17 --version-name 3.8 \
  "$OUT/compiled_res.zip"
javac -source 17 -target 17 -classpath "$ANDROID_JAR" -d "$OUT/classes" \
  $(find "$APP/src" -name '*.java')
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')
cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
keytool -genkeypair -v -keystore "$OUT/debug.keystore" -storepass android \
  -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
  -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
"$BT/apksigner" sign --ks "$OUT/debug.keystore" --ks-pass pass:android \
  --ks-key-alias androiddebugkey --key-pass pass:android \
  --out "$ROOT/orbitwatch.apk" "$OUT/aligned.apk"
ls -lh "$ROOT/orbitwatch.apk"
