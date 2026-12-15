#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

mkdir -p build/tests
javac -encoding UTF-8 -d build/tests \
  src/app/pingvox/{Rules,InterfaceText,UiTheme,VoiceDemo,AppUpdate,AnnouncementQueue}.java \
  tests/{Rules,UiTheme,AppUpdate}Test.java
for suite in RulesTest UiThemeTest AppUpdateTest; do
  java -cp build/tests "app.pingvox.$suite"
done

if [[ ${1:-} == --jvm-only ]]; then exit 0; fi
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-${LOCALAPPDATA:-}/Android/Sdk}}"
android_jar="$sdk/platforms/android-36/android.jar"
if [[ ! -f "$android_jar" ]]; then
  printf '%s\n' 'Android SDK Platform 36 is required. Set ANDROID_HOME or use --jvm-only.' >&2
  exit 1
fi
mkdir -p build/classes
javac -encoding UTF-8 --release 11 -classpath "$android_jar" -d build/classes src/app/pingvox/*.java
printf '%s\n' 'Android sources compiled against API 36.'
