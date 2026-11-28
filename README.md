# Weave

**Connecting ideas together**

Offline handwriting notebook for the TCL TAB 10s (passive capacitive stylus).
Kotlin + Android Views with a custom Canvas ink path.

## Build

Needs Android SDK (`platforms;android-34`, `build-tools;34.0.0`) and JDK 17.
Set `sdk.dir` in `local.properties` or export `ANDROID_HOME`.

```bash
./gradlew assembleDebug testDebugUnitTest lintDebug
```

Debug APK: `app/build/outputs/apk/debug/app-debug.apk`

## Stack

| | |
|---|---|
| AGP / Gradle / Kotlin | 8.5.2 / 8.9 / 1.9.24 |
| compileSdk / targetSdk / minSdk | 34 / 34 / 29 |

## Limits

- Offline only — no login, ads, analytics, cloud, OCR, AI, or network permission
- Note content stays on device
- Passive stylus may report as finger; palm rejection is best-effort
- Tagline is on the library screen only
