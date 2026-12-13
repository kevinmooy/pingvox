#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
: "${PINGVOX_UPLOAD_KEY:?Set the upload keystore path}"
: "${PINGVOX_UPLOAD_PASSWORD:?Set the upload keystore password}"
sdk="${ANDROID_HOME:-$LOCALAPPDATA/Android/Sdk}"
b="$sdk/build-tools/36.1.0"
j="$sdk/platforms/android-36/android.jar"
tool="build/tools/bundletool-all-1.18.3.jar"
mkdir -p build/tools
if [[ ! -f "$tool" ]]; then
  curl -fsSL --retry 2 -o "$tool.tmp" https://github.com/google/bundletool/releases/download/1.18.3/bundletool-all-1.18.3.jar
  mv -- "$tool.tmp" "$tool"
fi
bash build.sh
rm -rf -- build/bundle
mkdir -p build/bundle/base/{manifest,dex}
"$b/aapt2.exe" link --proto-format -I "$j" --manifest AndroidManifest.xml -o build/bundle/proto.apk build/resources.zip
(cd build/bundle/base && jar xf ../proto.apk AndroidManifest.xml resources.pb res && mv AndroidManifest.xml manifest/)
cp build/dex/classes.dex build/bundle/base/dex/
jar cMf build/bundle/base.zip -C build/bundle/base .
java -jar "$tool" build-bundle --modules=build/bundle/base.zip --output=build/bundle/unsigned.aab --overwrite
jarsigner -keystore "$PINGVOX_UPLOAD_KEY" -storepass:env PINGVOX_UPLOAD_PASSWORD -signedjar dist/PingVox-Play.aab build/bundle/unsigned.aab pingvox-upload
jarsigner -verify dist/PingVox-Play.aab
java -jar "$tool" validate --bundle=dist/PingVox-Play.aab
java -jar "$tool" dump manifest --bundle=dist/PingVox-Play.aab --module=base
