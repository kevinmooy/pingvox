# VoiceNotify: WhatsApp Voice Notification

VoiceNotify is an Android 13+ app that reads WhatsApp and WhatsApp Business message previews aloud and announces incoming calls when supported notifications are available. Automatic announcements play only when the screen is off and media audio is routed to your selected Bluetooth earbuds.

## Getting started

Version 0.2.1 uses the application ID `app.voicenotify`. Android installs it as a separate app from earlier releases. Grant notification access again and reselect your earbuds; previous settings are not migrated. Disable notification access for the old app to avoid duplicate announcements.

1. Download `VoiceNotify.apk` from [GitHub Releases](https://github.com/kevinmooy/voice-notify/releases) and install it.
2. Open VoiceNotify, grant notification access, and select your connected earbuds. Make sure **Media audio** is enabled in Android's Bluetooth settings.
3. Under **Language**, choose English (default), Bahasa Indonesia, Bahasa Melayu, or Simplified Chinese (简体中文). This changes the interface, default announcement phrases, and the language used to select an offline voice. Message text is read as received, not translated. If no offline voice is available, download one in Android's text-to-speech settings.
4. Use **Test voice** to preview a message or an incoming call. You can type a name or pick one from your contacts. Manual tests use the current audio output, including the phone speaker, and do not send messages or place calls.
5. Customize the announcement text with `{name}` and `{message}`. To skip announcements from specific chats or groups, add one name per line under **Excluded chats**. WhatsApp notifications will still appear as usual.

## Privacy

VoiceNotify does not store message contents, request internet access, or use Android Accessibility. Contact selection for voice tests uses Android's contact picker and does not require permission to read your entire contact list.

## Build locally on Windows

Requirements: a JDK, Android SDK Platform 35, Android SDK Build Tools 36.1.0, Git Bash, and `rg` (ripgrep).

From the project directory, run:

```bash
bash build.sh
```

The script runs the Java tests and builds a signed APK at `dist/VoiceNotify.apk`. It generates a local signing key in `build/` if one does not already exist. Do not commit the signing key. A locally built APK cannot update an installed copy signed with a different key.
