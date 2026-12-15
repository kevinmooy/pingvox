# Changelog

### [0.0.7](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.7)

- Notifications are spoken in arrival order. A new message waits for the current announcement to finish. Pending announcements are cleared if the audio route becomes unsafe.
- Added music ducking and pause requests through Android audio focus. PingVox no longer changes shared media volume.
- Chat exclusions merge duplicate notification titles with unread-message counts into one entry per conversation name.
- The signed APK now builds with Gradle while keeping the classic Android interface. The Compose preview remains a separate development variant.
- README and website screenshots now come from an Infinix Note 30 running Android 14. The website replaces the voice demo with screenshots, FAQs, and limitations.

- [0.0.6](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.6): In-app update installation, separate WhatsApp edition templates with tappable tokens, app language in Settings, and confirmation before clearing chat names. Test voice stays visible while editing.
- [0.0.5](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.5): Settings tab, screen-off preference, Inter typography, stricter audio-route checks, and no new chat names from a disabled source.
- [0.0.3](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.3): Blue dashboard, optional dark mode, and GitHub release notes in the app.
- [0.0.2](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.2): Voice Studio for trying messages and calls without sending anything.
- [0.0.1](https://github.com/kevinmooy/pingvox/releases/tag/v0.0.1): First GitHub release under the PingVox name.
