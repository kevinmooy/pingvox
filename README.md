# PingVox

Hear WhatsApp notifications through your earbuds without taking your phone out. PingVox runs on Android 13+, works with WhatsApp and WhatsApp Business, and can announce supported incoming-call notifications. This is great for those who is riding a bike.

[Download the latest APK](https://github.com/kevinmooy/pingvox/releases/latest) · [Website, screenshots, and FAQ](https://pingvox.kmooy.com/) · [Changelog](CHANGELOG.md)

## Why the screen-off default?

If your phone is already in your hand, you can read the notification yourself. PingVox is for when it stays in your pocket. It checks the selected audio output before reading aloud and asks before using a speaker, because people nearby could hear the announcement. You can change the screen rule in Settings.

## Screenshots

Captured on an Infinix Note 30 running Android 14, using the current development build. The status bar is cropped and the selected audio device name is masked.

| Device | Voice | Chats | Dark mode |
| :---: | :---: | :---: | :---: |
| ![Device tab](site/assets/screenshots/device.png) | ![Voice tab](site/assets/screenshots/voice.png) | ![Chats tab](site/assets/screenshots/chats.png) | ![Settings in dark mode](site/assets/screenshots/dark-mode.png) |

## Tested on

| Device | Android | Verified |
| --- | --- | --- |
| Infinix Note 30 (X6833B) | Android 14 (API 34) | Signed Gradle build 0.0.6 installed over the existing app without uninstalling. App launch verified. User confirmed chat filtering, screen-off-only playback on selected TWS, and music ducking. Speech stopped when TWS disconnected mid-announcement. |

## Get started

1. Install `PingVox.apk` from GitHub Releases. If you still use an older VoiceNotify installation, disable its notification access to avoid duplicate announcements.
2. In **Device**, grant notification access and choose an audio output. For Bluetooth earbuds, enable **Media audio** in Android settings.
3. Tap **Test voice** in the header. This sample can play through the current speaker. In **Voice**, choose an offline voice or edit the announcement templates for either WhatsApp edition. Change the interface language in **Settings**.
4. In **Chats**, exclude conversations you do not want read aloud. WhatsApp notifications still arrive as usual.

Open **Update** beside **About** to read release notes. Starting with v0.0.6, newer APKs can be downloaded in the app; Android may ask for permission or confirmation to install them.

In **Settings → Music during announcements**, you can leave music unchanged or ask Android to duck or pause it temporarily. PingVox does not change the shared media volume. Ducking and pausing depend on Android audio focus and the player; exact percentages are not available.

## Limitations and privacy

- Only previews included in Android notifications can be read. Incoming-call support depends on what the app or Android dialer reports.
- The picker lists chat names previously seen in eligible notifications, not the full WhatsApp roster. Clearing detected names keeps existing exclusions.
- PingVox needs an installed offline voice and does not translate messages. The TWS disconnect result applies to the tested handset and earbuds. End-to-end self-update is not yet verified. See [Testing](docs/TESTING.md).
- Message bodies are not stored or uploaded. Detected chat names and exclusions stay on the device. Internet access is for checking and downloading GitHub updates. The sample contact picker does not require full contact access.

Developed by [Kevin Moy](https://github.com/kevinmooy). Not affiliated with WhatsApp or Meta.

[Architecture](docs/ARCHITECTURE.md) · [Building and contributor checks](docs/BUILDING.md)
