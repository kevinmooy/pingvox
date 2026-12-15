# Testing

The device results below refer to the physical Infinix handset. JVM and emulator checks are not counted as handset testing.

## Physical handset: Infinix Note 30

The signed local Gradle build 0.0.6 (build 29) installed over the existing app and launched on an Infinix Note 30 (X6833B), Android 14 (API 34). The user confirmed that chat filtering, screen-off-only playback through the selected TWS, and music ducking worked. TWS model and WhatsApp version were not recorded. The user also confirmed that speech stopped when the selected TWS disconnected mid-announcement. The README screenshots show this physical handset.

## Physical-device checks still pending

| Scenario | Verify |
| --- | --- |
| Cancel and confirm speaker consent | Cancel keeps the prior selection; confirm enables the chosen route |
| WhatsApp Business, group messages, and incoming calls | Metadata and templates are handled as expected |
| Update between two updater-capable signed builds | Download, verification, any Android confirmation, and installed version advance |

Record the phone, Android version, TWS model, WhatsApp version, and actual result when running these checks. Use harmless sample messages. Emulator and JVM results do not establish Bluetooth privacy.
