# MUSE Native Android — Architecture

## Overview
- **Location:** `android/`
- **Package / Application ID:** `ir.muse.app`
- **Pattern:** Single Activity (`MainActivity`) + Jetpack Compose + Unidirectional Data Flow + Manual DI (`AppContainer`, mirroring `backend/internal/app/container.go`)
- **Theme:** **Tehran After Dark** (`#07080B` canvas, `#0D0F14`–`#202430` obsidian surfaces, `#2DD4BF` turquoise accent, `#F59E0B` amber, RTL-first)

## Package Structure
```
android/app/src/main/java/ir/muse/app/
├── AppContainer.kt              # Manual DI container
├── MuseApplication.kt           # Application entrypoint
├── MainActivity.kt              # Single Activity, edge-to-edge, splash, nav shell
├── core/
│   ├── designsystem/            # Color, Type, Theme, reusable Compose components
│   ├── datastore/               # Non-sensitive preferences (RTL, audio quality, recents)
│   ├── network/                 # ApiEnvelope, AuthInterceptor, TokenRefreshAuthenticator
│   └── security/                # AndroidKeyStore AES-256-GCM SecureTokenStorage
├── domain/model/                # Immutable domain models + 5 named PRESET_AVATARS
├── data/
│   ├── auth/                    # AuthApi, AuthRepository (OTP + refresh + profile)
│   └── music/                   # MusicApi, MusicRepository, LrcParser
├── playback/
│   ├── service/                 # MusePlaybackService (Media3 MediaSessionService)
│   └── controller/              # PlaybackController (MediaController bridge + StateFlow)
└── feature/
    ├── auth/                    # AuthScreen (Phone -> OTP -> Profile + NamedAvatarPicker)
    ├── home/                    # HomeScreen (hero card, new releases, popular)
    ├── search/                  # SearchScreen (debounced catalog search)
    ├── library/                 # LibraryScreen (liked tracks)
    ├── player/                  # MiniPlayerBar + FullscreenPlayerScreen (lyrics + queue)
    └── profile/                 # ProfileScreen (NamedAvatarPicker + logout)
```
