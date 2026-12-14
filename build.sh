#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
sdk="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"
j="$sdk/platforms/android-36/android.jar"
b="$sdk/build-tools/36.1.0"
rm -rf -- build/classes build/dex build/tests
mkdir -p build/{classes,dex,tests} dist
javac -encoding UTF-8 -d build/tests src/app/pingvox/{Rules,InterfaceText,UiTheme,VoiceDemo,AppUpdate}.java tests/{Rules,UiTheme,AppUpdate}Test.java
java -cp build/tests app.pingvox.RulesTest
java -cp build/tests app.pingvox.UiThemeTest
java -cp build/tests app.pingvox.AppUpdateTest
javac -encoding UTF-8 --release 11 -classpath "$j" -d build/classes src/app/pingvox/*.java
jar cf build/classes.jar -C build/classes .
"$b/d8.bat" --lib "$j" --min-api 33 --output build/dex build/classes.jar
"$b/aapt2.exe" compile --dir res -o build/resources.zip
"$b/aapt2.exe" link -I "$j" --manifest AndroidManifest.xml -o build/unsigned.apk build/resources.zip
jar uf build/unsigned.apk -C build/dex classes.dex
"$b/zipalign.exe" -f 4 build/unsigned.apk build/aligned.apk
if [[ -n ${PINGVOX_SIGNING_KEY:-} ]]; then
  : "${PINGVOX_SIGNING_ALIAS:?Set the signing alias}" "${PINGVOX_SIGNING_STOREPASS:?Set the keystore password}" "${PINGVOX_SIGNING_KEYPASS:?Set the key password}"
  export PINGVOX_SIGNING_STOREPASS PINGVOX_SIGNING_KEYPASS
  "$b/apksigner.bat" sign --ks "$PINGVOX_SIGNING_KEY" --ks-key-alias "$PINGVOX_SIGNING_ALIAS" --ks-pass env:PINGVOX_SIGNING_STOREPASS --key-pass env:PINGVOX_SIGNING_KEYPASS --out dist/PingVox.apk build/aligned.apk
else
  powershell.exe -NoProfile -File "$(cygpath -m "$PWD/sign-local-apk.ps1")" -Signer "$(cygpath -m "$b/apksigner.bat")"
fi
cert=$("$b/apksigner.bat" verify --print-certs dist/PingVox.apk)
if ! printf '%s\n' "$cert" | tr -d '\r' | rg -qx 'Signer #1 certificate SHA-256 digest: 433b8e294141c1b2955b9e9521c8f39f3bab4e6334d5166ea6b898ade0ed7dff'; then
  rm -f -- dist/PingVox.apk dist/PingVox.apk.idsig
  printf '%s\n' 'Refusing APK: certificate does not match the published PingVox signing identity.' >&2
  exit 1
fi
"$b/apksigner.bat" verify --verbose dist/PingVox.apk
"$b/aapt.exe" dump badging dist/PingVox.apk | rg '^package:|^sdkVersion:|^targetSdkVersion:|^launchable-activity:'
