#!/bin/bash
set -euo pipefail
ROOT=~/workspace/android-build
export JAVA_HOME=$ROOT/tools/jdk17
export PATH=$JAVA_HOME/bin:$PATH
BT=$ROOT/tools/sdk/build-tools/34.0.0
ANDROID_JAR=$ROOT/tools/sdk/platforms/android-34/android.jar
APP=$ROOT/app
OUT=$ROOT/out
rm -rf "$OUT" && mkdir -p "$OUT/classes" "$OUT/dex"

echo "== aapt2 compile =="
"$BT/aapt2" compile --dir "$APP/res" -o "$OUT/compiled_res.zip"

echo "== aapt2 link =="
"$BT/aapt2" link -o "$OUT/unsigned.apk" \
  -I "$ANDROID_JAR" \
  --manifest "$APP/AndroidManifest.xml" \
  -A "$APP/assets" \
  --min-sdk-version 26 --target-sdk-version 34 \
  --version-code 17 --version-name 3.8 \
  "$OUT/compiled_res.zip"

echo "== javac =="
javac -source 17 -target 17 -classpath "$ANDROID_JAR" -d "$OUT/classes" \
  $(find "$APP/src" -name '*.java')

echo "== d8 =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== add dex =="
cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex

echo "== zipalign =="
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

echo "== keystore =="
if [ ! -f "$ROOT/debug.keystore" ]; then
  keytool -genkeypair -v -keystore "$ROOT/debug.keystore" -storepass android \
    -alias androiddebugkey -keypass android -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Android Debug,O=Android,C=US" >/dev/null 2>&1
fi

echo "== sign =="
mkdir -p ~/workspace/your_files
"$BT/apksigner" sign --ks "$ROOT/debug.keystore" --ks-pass pass:android \
  --ks-key-alias androiddebugkey --key-pass pass:android \
  --out ~/workspace/your_files/orbitwatch.apk "$OUT/aligned.apk"

echo "== done =="
ls -lh ~/workspace/your_files/orbitwatch.apk
