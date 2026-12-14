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
if [ ! -f build/local-debug.jks ]; then
  keytool -genkeypair -keystore build/local-debug.jks -storepass android -keypass android -alias localdebug -dname 'CN=PingVox Local Debug' -keyalg RSA -keysize 2048 -validity 3650
fi
"$b/apksigner.bat" sign --ks build/local-debug.jks --ks-key-alias localdebug --ks-pass pass:android --key-pass pass:android --out dist/PingVox.apk build/aligned.apk
"$b/apksigner.bat" verify --verbose dist/PingVox.apk
"$b/aapt.exe" dump badging dist/PingVox.apk | rg '^package:|^sdkVersion:|^targetSdkVersion:|^launchable-activity:'
