# Architecture

PingVox uses `NotificationListenerService` to receive Android notification previews after the user enables access. It does not scrape screens or read WhatsApp’s database.

- `Reader` filters notification sources, applies the screen and selected audio-output rules, and hands eligible announcements to Android Text-to-Speech. `Voices` selects installed offline voices.
- `Rules` holds formatting and policy logic with no Android dependencies. `VoiceDemo` shares that formatting for manual previews.
- `MainActivity` owns the native widgets for settings and Voice Studio. Saved preferences and unsaved UI drafts are separate. Its size is a maintenance cost; extract one panel at a time and preserve settings keys and draft restoration.
- `GitHubUpdate` reads stable release metadata. `UpdateInstaller` verifies the APK digest, package, version, and signing certificate before giving it to Android’s installer. The pinned certificate preserves update identity independently of the hosting account.

## Build trade-offs

The existing Java code uses platform APIs without third-party runtime libraries. The project now has a Gradle `:app` module with Kotlin enabled and Kotlin-hosted regression tests. Gradle builds the development APK and the release candidate. `build-release.sh` signs the Gradle release using the existing signing identity; the Windows SDK-tool pipeline remains a fallback. Keeping the package, preference keys, and signing identity stable lets us migrate UI screens independently. Classic native Views are the default in Gradle debug and release builds. The separate `composePreview` variant renders Device, Voice, Chats, Settings, and Voice Studio in Compose. `PanelBridge` connects those screens to the existing Java activity, which still owns the app shell, Android dialogs, notification authorization, draft persistence, and offline speech. The legacy build retains Views fallbacks. No preference keys were replaced. See [Building](BUILDING.md).
