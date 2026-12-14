# PingVox: Voice Notifications

PingVox is an Android 13+ app that reads WhatsApp and WhatsApp Business message previews aloud and announces incoming calls when supported notifications are available. Automatic announcements play only when the screen is off and media audio is routed to your selected device. Phone and Bluetooth speakers require an explicit privacy confirmation.

## Getting started

PingVox uses the application ID `app.pingvox`. Android installs it separately from earlier releases. Grant notification access again and reselect your earbuds; previous settings are not migrated. Disable notification access for the old app to avoid duplicate announcements.

1. Download `PingVox.apk` from [GitHub Releases](https://github.com/kevinmooy/pingvox/releases) and install it.
2. Open the **Device** tab in PingVox, grant notification access, and choose an audio output: Bluetooth earbuds, phone speaker, or Bluetooth speaker. If you choose a speaker, people nearby can hear your announcements. For Bluetooth, enable **Media audio** in Android settings.
3. In the **Voice** tab, under **App language**, choose English (default), Bahasa Indonesia, Bahasa Melayu, or Simplified Chinese (简体中文). App language changes the interface. Set Voice language separately to choose the language for default announcement phrases and available offline voices. Message text is read as received, not translated. If no offline voice is available, download one in Android's text-to-speech settings.
4. Tap the floating **Test voice** button from any tab to preview a message or an incoming call. You can type a name or pick one from your contacts. Manual tests use the current audio output, including the phone speaker, and do not send messages or place calls.
5. Customize the announcement text with `{name}` and `{message}`. WhatsApp and WhatsApp Business can each be enabled separately, with their own message and call templates. The manual test sheet can preview either template set. To skip announcements from specific chats or groups, add one name per line in the **Chats** tab. You can also select a chat from names collected from WhatsApp notifications on this device. The picker cannot list chats that have not sent a notification. WhatsApp notifications will still appear as usual.

## Developer and privacy

Developed by Kevin Moy (`kevinmooy`). The in-app **About** dialog shows the version and privacy details. PingVox is not affiliated with WhatsApp or Meta.

PingVox only stores observed chat names locally for the exclusion picker. You can clear those names in the app. It does not store or upload message contents or use Android Accessibility. The **Update** button checks GitHub’s public release metadata without sending notifications, contacts, or settings. A red dot indicates a newer stable APK. Downloads open on GitHub; installation is manual. Contact selection for voice tests uses Android's contact picker and does not require permission to read your entire contact list.

## Build locally on Windows

Requirements: a JDK, Android SDK Platform 36, Android SDK Build Tools 36.1.0, Git Bash, and `rg` (ripgrep).

From the project directory, run:

```bash
bash build.sh
```

The script runs the Java tests and builds a signed APK at `dist/PingVox.apk`. It generates a local signing key in `build/` if one does not already exist. Do not commit the signing key. A locally built APK cannot update an installed copy signed with a different key.

## Build a Google Play App Bundle

Set `PINGVOX_UPLOAD_KEY` to the path to your private upload keystore (alias `pingvox-upload`) and `PINGVOX_UPLOAD_PASSWORD` in your local environment. Keep both outside Git. Run `bash build-aab.sh` to build, sign, and validate `dist/PingVox-Play.aab`. Upload the bundle to the Internal testing track in Play Console.
