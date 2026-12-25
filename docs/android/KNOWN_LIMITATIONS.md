# MUSE Native Android — Known Limitations & Verification Status

## Build & Runtime Verification Status
- Source code, manifest, resources, brand icons, 5 named avatars (`نوا`, `آوا`, `سروش`, `ترانه`, `کیان`), and `LrcParserTest.kt` have been written in `android/`.
- **Gradle execution note:** The `gradle-run` wrapper script (`/home/mmk/.agents/skills/gradle-run/scripts/gradle_run.py`) was not present in the environment, and `gradle --version` failed inside the sandbox due to read-only native library loading. Therefore, `:app:testDebugUnitTest` and `:app:assembleDebug` were **not** executed in this session.
- **Device verification:** No AVD or physical Android device was attached in this session. Background playback, lock screen controls, Bluetooth switching, and audio focus must be verified on a real emulator/device after building the APK.

## Next Commands (Local / CI)
```bash
cd android
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebug
```
The output APK will be generated at `android/app/build/outputs/apk/debug/app-debug.apk`.
