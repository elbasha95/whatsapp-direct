#!/usr/bin/env bash
# Builds WhatsAppDirect.apk with plain aapt2 + javac + d8 (no Gradle/AndroidX).
set -euo pipefail
cd "$(dirname "$0")"

export JAVA_HOME="$PWD/tools/jdk"
export PATH="$JAVA_HOME/bin:$PATH"
SDK="$PWD/tools/android-sdk"
BT="$SDK/build-tools/34.0.0"
ANDROID_JAR="$SDK/platforms/android-35/android.jar"
OUT="$PWD/build"
KEYSTORE="$PWD/release.keystore"
# Local self-signed key for this personal app. Keep this keystore + password:
# future updates MUST be signed with the same key to install over this version.
KS_PASS="${KS_PASS:?set KS_PASS env var to your keystore password}"

rm -rf "$OUT"
mkdir -p "$OUT/compiled" "$OUT/classes" "$OUT/dex" "$OUT/gen"

echo "== compile resources =="
"$BT/aapt2" compile --dir app/res -o "$OUT/compiled/res.zip"

echo "== link resources + manifest =="
"$BT/aapt2" link \
  -I "$ANDROID_JAR" \
  --manifest app/AndroidManifest.xml \
  --java "$OUT/gen" \
  -o "$OUT/unsigned.apk" \
  "$OUT/compiled/res.zip"

echo "== compile java =="
find app/src -name '*.java' > "$OUT/sources.txt"
javac -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$ANDROID_JAR" \
  -d "$OUT/classes" \
  @"$OUT/sources.txt"

echo "== dex =="
"$BT/d8" --lib "$ANDROID_JAR" --min-api 26 \
  --output "$OUT/dex" \
  $(find "$OUT/classes" -name '*.class')

echo "== add dex to apk =="
(cd "$OUT/dex" && zip -q "$OUT/unsigned.apk" classes.dex)

echo "== zipalign =="
"$BT/zipalign" -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f "$KEYSTORE" ]; then
  echo "== generate signing keystore =="
  keytool -genkeypair -keystore "$KEYSTORE" -alias whatsappdirect \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -storepass "$KS_PASS" -keypass "$KS_PASS" \
    -dname "CN=mohamed, O=Personal, C=EG" >/dev/null 2>&1
fi

echo "== sign =="
mkdir -p "$PWD/../your_files"
"$BT/apksigner" sign \
  --ks "$KEYSTORE" --ks-key-alias whatsappdirect \
  --ks-pass "pass:$KS_PASS" --key-pass "pass:$KS_PASS" \
  --out "$PWD/../your_files/WhatsAppDirect.apk" \
  "$OUT/aligned.apk"

echo "== verify =="
"$BT/apksigner" verify --verbose --print-certs "$PWD/../your_files/WhatsAppDirect.apk"
"$BT/aapt2" dump badging "$PWD/../your_files/WhatsAppDirect.apk"
ls -lh "$PWD/../your_files/WhatsAppDirect.apk"
echo "BUILD OK"
