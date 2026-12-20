#!/usr/bin/env bash
# build-apk.sh — Android APK (debug) yasash, Gradle'siz.
# Asboblar: aapt2 -> javac -> d8 -> jar -> zipalign -> apksigner
# Talab: ANDROID_SDK_ROOT yoki ANDROID_HOME, JDK 17 (javac, jar, keytool PATH'da)
set -e

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"
SDK_ROOT="${ANDROID_SDK_ROOT:-${ANDROID_HOME:-}}"
if [ -z "$SDK_ROOT" ]; then
  echo "ERROR: ANDROID_SDK_ROOT yoki ANDROID_HOME o'rnatilmagan"; exit 1
fi

RES_DIR="$SCRIPT_DIR/res"
SRC_DIR="$SCRIPT_DIR/src"
MANIFEST="$SCRIPT_DIR/AndroidManifest.xml"
BUILD_DIR="$SCRIPT_DIR/build"
RELEASE_DIR="$PROJECT_DIR/release"

# Pick the newest installed build-tools and platform; fall back to 35.0.0 / android-35.
BT="$SDK_ROOT/build-tools/35.0.0"
if [ -d "$SDK_ROOT/build-tools" ]; then
  NEWEST_BT="$(ls -1 "$SDK_ROOT/build-tools" 2>/dev/null | sort -V | tail -1)"
  if [ -n "$NEWEST_BT" ] && [ -x "$SDK_ROOT/build-tools/$NEWEST_BT/aapt2.exe" ]; then
    BT="$SDK_ROOT/build-tools/$NEWEST_BT"
  fi
fi
AAPT2="$BT/aapt2.exe"
D8="$BT/d8.bat"
ZIPALIGN="$BT/zipalign.exe"
APKSIGNER="$BT/apksigner.bat"
PLATFORM="$SDK_ROOT/platforms/android-35/android.jar"
if [ ! -f "$PLATFORM" ] && [ -d "$SDK_ROOT/platforms" ]; then
  for p in $(ls -1 "$SDK_ROOT/platforms" 2>/dev/null | sort -Vr); do
    if [ -f "$SDK_ROOT/platforms/$p/android.jar" ]; then
      PLATFORM="$SDK_ROOT/platforms/$p/android.jar"
      break
    fi
  done
fi
if [ ! -f "$PLATFORM" ]; then
  echo "ERROR: android.jar topilmadi: $SDK_ROOT/platforms"; exit 1
fi

# Windows batch asboblari (d8, apksigner) Git Bash yo'llarini (.exe/.bat) tushunmaydi —
# ularga cygpath -w qilingan C:\ yo'llarini beramiz, javac ga esa POSIX yo'l yetarli.
win() { cygpath -w "$1"; }
PLATFORM_W="$(win "$PLATFORM")"
D8_W="$(win "$D8")"
APKSIGNER_W="$(win "$APKSIGNER")"

mkdir -p "$BUILD_DIR" "$RELEASE_DIR"
cd "$SCRIPT_DIR"

echo "=== Step 0: sound assets (res/raw) ==="
mkdir -p "$RES_DIR/raw"
SND="$PROJECT_DIR/java/resources/sounds"
cp "$SND/step.wav" "$RES_DIR/raw/step.wav"
cp "$SND/break.wav" "$RES_DIR/raw/blockbreak.wav"
cp "$SND/place.wav" "$RES_DIR/raw/blockplace.wav"
cp "$SND/splash.wav" "$RES_DIR/raw/splash.wav"
cp "$SND/click.wav" "$RES_DIR/raw/click.wav"
cp "$SND/hurt.wav" "$RES_DIR/raw/hurt.wav"
cp "$SND/open.wav" "$RES_DIR/raw/open.wav"
for i in 1 2 3 4; do cp "$SND/music$i.wav" "$RES_DIR/raw/music$i.wav"; done

echo "=== Step 1: Compile resources ==="
"$AAPT2" compile --dir "$RES_DIR" -o "$BUILD_DIR/res.zip"

echo "=== Step 2: Link APK ==="
"$AAPT2" link -o "$BUILD_DIR/base.apk" \
  -I "$PLATFORM" \
  --manifest "$MANIFEST" \
  --java "$BUILD_DIR/gen" \
  --auto-add-overlay \
  --min-sdk-version 24 \
  --target-sdk-version 34 \
  "$BUILD_DIR/res.zip"

echo "=== Step 3: Compile Java sources ==="
rm -rf "$BUILD_DIR/classes"
mkdir -p "$BUILD_DIR/classes"
# sources.txt Windows yo'llari bilan (javac @file POSIX /c/ yo'lni \\c\ deb o'qiydi)
find "$SRC_DIR" -name "*.java" | while read f; do cygpath -w "$f"; done > "$BUILD_DIR/sources.txt"
# Generated resources class (R.java): needed for res/raw sounds.
find "$BUILD_DIR/gen" -name "*.java" | while read f; do cygpath -w "$f"; done >> "$BUILD_DIR/sources.txt"
if [ ! -s "$BUILD_DIR/sources.txt" ]; then
  echo "ERROR: Hech qanday .java fayl topilmadi: $SRC_DIR"; exit 1
fi
javac -encoding UTF-8 --release 11 -cp "$PLATFORM" -d "$BUILD_DIR/classes" @"$BUILD_DIR/sources.txt"

echo "=== Step 4: Build DEX with d8 ==="
rm -rf "$BUILD_DIR/dex"
mkdir -p "$BUILD_DIR/dex"
# .class fayllarini Windows yo'li bilan beramiz (cmd.exe POSIX yo'lni buzadi)
# shell glob'i bilan: har bir fayl alohida argument
CLASS_ARGS=""
for f in $(find "$BUILD_DIR/classes" -name "*.class"); do
  CLASS_ARGS="$CLASS_ARGS $(win "$f")"
done
cmd.exe //c "$D8_W" --lib "$PLATFORM_W" --output "$(win "$BUILD_DIR/dex")" $CLASS_ARGS

echo "=== Step 5: classes.dex ni base.apk ga qo'shish ==="
if [ ! -f "$BUILD_DIR/dex/classes.dex" ]; then
  echo "ERROR: classes.dex topilmadi: $BUILD_DIR/dex/classes.dex"; exit 1
fi
# zip' komanda yo'q — JDK ning jar asbobini ishlatamiz (base.apk ham zip)
(cd "$BUILD_DIR/dex" && jar uf "$BUILD_DIR/base.apk" classes.dex)

echo "=== Step 6: zipalign ==="
"$ZIPALIGN" -f 4 "$BUILD_DIR/base.apk" "$BUILD_DIR/aligned.apk"

echo "=== Step 7: apksigner sign ==="
KEYSTORE="$USERPROFILE/.android/debug.keystore"
KEYSTORE_W="$(win "$KEYSTORE")"
if [ ! -f "$KEYSTORE" ]; then
  echo "Debug keystore yaratilmoqda: $KEYSTORE_W"
  keytool -genkeypair \
    -alias androiddebugkey -keypass android -storepass android \
    -dname "CN=Android Debug,O=Android,C=US" \
    -keystore "$KEYSTORE_W" -storetype PKCS12 -validity 9999
fi
VERSION_NAME="$(grep -o 'android:versionName="[^"]*"' "$MANIFEST" | head -1 | sed 's/.*="//; s/"//')"
if [ -z "$VERSION_NAME" ]; then VERSION_NAME="3.5.0"; fi
OUT_APK="$RELEASE_DIR/WebsusCraft-$VERSION_NAME.apk"
cmd.exe //c "$APKSIGNER_W" sign \
  --ks "$KEYSTORE_W" \
  --ks-pass pass:android \
  --key-pass pass:android \
  --out "$(win "$OUT_APK")" "$(win "$BUILD_DIR/aligned.apk")"

echo "=== Step 8: Verify ==="
cmd.exe //c "$APKSIGNER_W" verify --verbose "$(win "$OUT_APK")"

echo "=== Step 9: Badging ==="
"$AAPT2" dump badging "$OUT_APK"

echo ""
echo "APK built: $OUT_APK"
ls -lh "$OUT_APK"
unzip -l "$OUT_APK"