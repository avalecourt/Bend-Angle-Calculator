#!/usr/bin/env bash
set -euo pipefail

# Builds a self-contained, signed Android APK (Bend-Angle-Calculator.apk)
# directly using Android SDK build-tools (aapt2, javac, d8, zipalign, apksigner).
# Zero Maven/Gradle network downloads required.

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
REPO_ROOT="$(cd "$SCRIPT_DIR/.." && pwd)"
SDK="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-/opt/android-sdk}}"
BUILD_TOOLS="${SDK}/build-tools/35.0.0"
PLATFORM="${SDK}/platforms/android-35/android.jar"

BUILD_DIR="$SCRIPT_DIR/build"
RES_DIR="$BUILD_DIR/res"
ASSETS_DIR="$BUILD_DIR/assets/www"
GEN_DIR="$BUILD_DIR/gen"
OBJ_DIR="$BUILD_DIR/obj"
DEX_DIR="$BUILD_DIR/dex"
OUT_APK="$BUILD_DIR/Bend-Angle-Calculator.apk"
KEYSTORE="${APK_KEYSTORE:-$BUILD_DIR/release.keystore}"
KEY_ALIAS="${APK_KEY_ALIAS:-bendcalc}"
KEY_PASS="${APK_KEY_PASS:-bendcalc-android-release}"

rm -rf "$BUILD_DIR"
mkdir -p "$RES_DIR/values" "$RES_DIR/mipmap-xxhdpi" "$RES_DIR/mipmap-xxxhdpi" "$RES_DIR/mipmap-anydpi-v26" \
         "$ASSETS_DIR/icons" "$GEN_DIR" "$OBJ_DIR" "$DEX_DIR"

# 1. Stage offline web app assets from repo root
cp "$REPO_ROOT/index.html" "$ASSETS_DIR/index.html"
cp "$REPO_ROOT/icons/icon-192.png" "$ASSETS_DIR/icons/icon-192.png"
cp "$REPO_ROOT/icons/icon-512.png" "$ASSETS_DIR/icons/icon-512.png"

# 2. Stage Android resources & adaptive launcher icons (crisp on Samsung One UI / Fold 7)
cp "$SCRIPT_DIR/res/values/styles.xml" "$RES_DIR/values/styles.xml"
cp "$REPO_ROOT/icons/icon-192.png" "$RES_DIR/mipmap-xxhdpi/ic_launcher.png"
cp "$REPO_ROOT/icons/icon-192.png" "$RES_DIR/mipmap-xxhdpi/ic_launcher_round.png"
cp "$REPO_ROOT/icons/icon-512.png" "$RES_DIR/mipmap-xxxhdpi/ic_launcher.png"
cp "$REPO_ROOT/icons/icon-512.png" "$RES_DIR/mipmap-xxxhdpi/ic_launcher_round.png"
cp "$REPO_ROOT/icons/icon-512-maskable.png" "$RES_DIR/mipmap-xxxhdpi/ic_launcher_foreground.png"

cat > "$RES_DIR/values/colors.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="ic_launcher_background">#F59E0B</color>
</resources>
EOF

cat > "$RES_DIR/mipmap-anydpi-v26/ic_launcher.xml" <<'EOF'
<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@color/ic_launcher_background"/>
    <foreground android:drawable="@mipmap/ic_launcher_foreground"/>
</adaptive-icon>
EOF
cp "$RES_DIR/mipmap-anydpi-v26/ic_launcher.xml" "$RES_DIR/mipmap-anydpi-v26/ic_launcher_round.xml"

# 3. Compile & link Android resources with aapt2
"$BUILD_TOOLS/aapt2" compile --dir "$RES_DIR" -o "$BUILD_DIR/res.zip"
"$BUILD_TOOLS/aapt2" link \
  -I "$PLATFORM" \
  --manifest "$SCRIPT_DIR/AndroidManifest.xml" \
  --java "$GEN_DIR" \
  -A "$BUILD_DIR/assets" \
  -o "$BUILD_DIR/unaligned.apk" \
  "$BUILD_DIR/res.zip"

# 4. Compile Java sources & convert bytecode to Android DEX
find "$SCRIPT_DIR/src" "$GEN_DIR" -name '*.java' > "$BUILD_DIR/sources.txt"
javac --release 11 -classpath "$PLATFORM" -d "$OBJ_DIR" @"$BUILD_DIR/sources.txt"
"$BUILD_TOOLS/d8" --min-api 26 --lib "$PLATFORM" --output "$DEX_DIR" $(find "$OBJ_DIR" -name '*.class')

# 5. Bundle classes.dex into APK (must be stored uncompressed or cleanly added)
(cd "$DEX_DIR" && zip -q -u "$BUILD_DIR/unaligned.apk" classes.dex)

# 6. Align APK on 4-byte boundaries (required for Android 11+)
"$BUILD_TOOLS/zipalign" -f -p 4 "$BUILD_DIR/unaligned.apk" "$BUILD_DIR/aligned.apk"

# 7. Generate signing keystore if not provided & sign with v1+v2+v3 APK signatures
if [ ! -f "$KEYSTORE" ]; then
  keytool -genkeypair -v \
    -keystore "$KEYSTORE" \
    -storepass "$KEY_PASS" \
    -keypass "$KEY_PASS" \
    -alias "$KEY_ALIAS" \
    -keyalg RSA -keysize 2048 -validity 10000 \
    -dname "CN=Bend Angle Calculator, OU=Field Tools, O=AGL, L=US, S=GA, C=US" >/dev/null 2>&1
fi

"$BUILD_TOOLS/apksigner" sign \
  --ks "$KEYSTORE" \
  --ks-key-alias "$KEY_ALIAS" \
  --ks-pass "pass:$KEY_PASS" \
  --key-pass "pass:$KEY_PASS" \
  --out "$OUT_APK" \
  "$BUILD_DIR/aligned.apk"

"$BUILD_TOOLS/apksigner" verify --print-certs "$OUT_APK"
ls -lh "$OUT_APK"
