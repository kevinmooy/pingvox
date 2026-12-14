#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

export ANDROID_HOME="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$(cygpath -m "$LOCALAPPDATA/Android/Sdk")}}"
tools="$ANDROID_HOME/build-tools/36.1.0"
unsigned=app/build/outputs/apk/release/app-release-unsigned.apk
mkdir -p dist
stage=$(mktemp -d dist/.release.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
staged="$stage/PingVox.apk"

bash gradlew --no-daemon :app:testReleaseUnitTest :app:assembleRelease
if [[ -n ${PINGVOX_SIGNING_KEY:-} ]]; then
  : "${PINGVOX_SIGNING_ALIAS:?Set the signing alias}" "${PINGVOX_SIGNING_STOREPASS:?Set the keystore password}" "${PINGVOX_SIGNING_KEYPASS:?Set the key password}"
  export PINGVOX_SIGNING_STOREPASS PINGVOX_SIGNING_KEYPASS
  "$tools/apksigner.bat" sign --ks "$PINGVOX_SIGNING_KEY" --ks-key-alias "$PINGVOX_SIGNING_ALIAS" --ks-pass env:PINGVOX_SIGNING_STOREPASS --key-pass env:PINGVOX_SIGNING_KEYPASS --out "$staged" "$unsigned"
else
  powershell.exe -NoProfile -File "$(cygpath -m "$PWD/sign-local-apk.ps1")" \
    -Signer "$(cygpath -m "$tools/apksigner.bat")" -InputApk "$unsigned" -OutputApk "$staged"
fi

cert=$("$tools/apksigner.bat" verify --print-certs "$staged")
expected=433b8e294141c1b2955b9e9521c8f39f3bab4e6334d5166ea6b898ade0ed7dff
if ! printf '%s\n' "$cert" | tr -d '\r' | rg -qx "Signer #1 certificate SHA-256 digest: $expected"; then
  printf '%s\n' 'Refusing APK: certificate does not match the published PingVox signing identity.' >&2
  exit 1
fi
badging=$("$tools/aapt.exe" dump badging "$staged")
if ! printf '%s\n' "$badging" | rg -q "^package: name='app\.pingvox' " ||
   printf '%s\n' "$badging" | rg -q '^application-debuggable'; then
  printf '%s\n' 'Refusing APK: expected a non-debuggable app.pingvox package.' >&2
  exit 1
fi
printf '%s\n' "$badging" | rg '^package:|^sdkVersion:|^targetSdkVersion:'
mv -f "$staged" dist/PingVox.apk
rm -f -- dist/PingVox.apk.idsig
printf 'Signed Gradle release: %s\n' dist/PingVox.apk
