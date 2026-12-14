# Testing

## Verified on MuMuPlayer

Android 15 (API 35), PingVox 0.0.6. Verified installation and launch, template token insertion, Test voice visibility while editing, and the published GitHub release notes in Update. The README screenshots are from this emulator. An ADB install does not verify self-update.

## Gradle development build

On MuMuPlayer (Android 15), the `app.pingvox.dev` build opens the Compose Settings screen. Dark mode toggles, screen-off-only defaults to on, the changed checkbox survives relaunch, and the Device card reflects both states. The public package is separate. The signed Gradle release candidate (`app.pingvox`, build 29) also installed over the existing MuMu copy without uninstalling. Its Compose Settings screen passed the dark mode, screen-off checkbox, preference persistence, and Device copy checks. The signed build also rendered Compose Chats, showed the stored exclusion count, and allowed dismissing the clear-names confirmation without deleting data. The signed Gradle build also passed Device status and audio-row rendering, template-token insertion in the Business Voice panel, and Voice Studio switching between message and call, opening the sample editor, and dismissing back to the app. This was a same-version ADB replacement, not an in-app update.

## Physical handset: Infinix Note 30

An early Sapa TWS build (the predecessor of PingVox) installed via ADB and launched on an Infinix Note 30 (X6833B) running Android 14. This does not verify the current PingVox build, notification speech, or Bluetooth playback on that handset.

## Physical-device checks still pending

| Scenario | Verify |
| --- | --- |
| Send a sample notification with the screen on and screen-off-only enabled | No automatic speech |
| Send a sample notification with the screen off and selected earbuds connected | Speech goes to the selected earbuds |
| Disconnect TWS mid-announcement | Speech stops; listen for any audio routed to the phone speaker |
| Cancel and confirm speaker consent | Cancel keeps the prior selection; confirm enables the chosen route |
| WhatsApp Business, group messages, and incoming calls | Metadata and templates are handled as expected |
| Update between two updater-capable signed builds | Download, verification, any Android confirmation, and installed version advance |

Record the phone, Android version, TWS model, WhatsApp version, and actual result when running these checks. Use harmless sample messages. Emulator and JVM results do not establish Bluetooth privacy.
