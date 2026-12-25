# MUSE Native Android — Tech Stack

| Concern | Choice | Version |
|---|---|---|
| Language | Kotlin | 2.1.20 |
| Build Tool | AGP / Gradle | 9.4.1 / 9.8.2 |
| UI Framework | Jetpack Compose BOM / Material 3 | 2025.05.00 |
| Playback | AndroidX Media3 (ExoPlayer + Session + OkHttp DataSource) | 1.6.1 |
| Networking | Retrofit + OkHttp + Kotlinx Serialization | 2.11.0 / 4.12.0 / 1.8.1 |
| Image Loading | Coil 3 (Compose + OkHttp) | 3.1.0 |
| Storage | DataStore Preferences + AndroidKeyStore AES-256-GCM | 1.1.4 |
| Concurrency | Kotlin Coroutines | 1.10.2 |
| Testing | JUnit 4 + MockK + Turbine + Coroutines Test | 4.13.2 / 1.14.2 / 1.2.0 |

Dependency mirrors in `android/settings.gradle.kts` prioritize Iranian/regional mirrors (`maven.myket.ir`, `en-mirror.ir`, Aliyun) before `google()` and `mavenCentral()`.
