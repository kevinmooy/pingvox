# Build and verify PingVox

## Android Studio and Gradle

Open the repository root in Android Studio and sync the `:app` module. Use JDK 17+ and Android SDK Platform 36. From Git Bash or Linux, run `bash gradlew :app:testDebugUnitTest :app:assembleDebug`; from Windows PowerShell use `./gradlew.bat :app:testDebugUnitTest :app:assembleDebug`. GitHub Actions runs the same tasks without release credentials.

The debug APK at `app/build/outputs/apk/debug/app-debug.apk` uses `app.pingvox.dev` so it can coexist with the GitHub app with separate settings. The debug and signed Gradle builds use the classic Android Views UI. For the separate experimental Compose UI, run `bash gradlew :app:assembleComposePreview` and install the `app.pingvox.compose` APK from `app/build/outputs/apk/composePreview/`. It does not replace the public app.

For a quick check without Android SDK or signing keys, run `bash check.sh --jvm-only`.

## Signed APK on Windows

Install JDK 17+, Android SDK Platform 36 and Build Tools 36.1.0, Git Bash, and ripgrep. Run `bash build-release.sh`. It runs release unit tests, builds the Gradle APK, and verifies its package and certificate before placing it at `dist/PingVox.apk`.

The maintainer’s existing signing key lives outside the checkout at `%LOCALAPPDATA%\PingVox\signing`; the password is protected with current-user Windows DPAPI. To use an independently provisioned copy of the same key, supply `PINGVOX_SIGNING_KEY`, `PINGVOX_SIGNING_ALIAS`, `PINGVOX_SIGNING_STOREPASS`, and `PINGVOX_SIGNING_KEYPASS` through a secure environment. Keep a recoverable encrypted backup outside the checkout. Do not commit private keys, passwords, or APKs.
