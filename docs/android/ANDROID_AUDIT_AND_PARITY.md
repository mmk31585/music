# MUSE Android — Audit, One UI / Material 3 Review & Frontend Parity Report

## 1. Strengths (Already Implemented in `android-music`)
- **Native Media3 Architecture:** Single `ExoPlayer` inside `MusePlaybackService` (`MediaSessionService`, `foregroundServiceType="mediaPlayback"`), `DefaultLoadControl` tuned for slow networks (`1.5s` start, `4s` rebuffer cushion, `60s` forward buffer, `30s` back-buffer), `DefaultLoadErrorHandlingPolicy(5 retries)`, and `500 MB` `SimpleCache`.
- **Smooth Transitions & Prefetch (Updated):** Volume fade-out/fade-in on skip/switch/pause/resume (`3505363`), **early next-track prefetch** when `<= 25s` remain or `>= 70%` played (`910653e`), and **bounded 120-entry LRU `trackCache`** to prevent heap growth on long sessions.
- **Lock Screen Player (Samsung Music / One UI Style — Updated):**
  - Launches automatically on `Intent.ACTION_SCREEN_OFF` whenever `player.isPlaying` (even when the app is in the background) via overlay launch or silent high-priority full-screen intent notification.
  - Shows live clock/date, large `248dp` rounded artwork with dynamic accent glow, **larger 3-line synced lyrics preview (`21sp` active + prev/next context, tap to expand to `24sp/18sp` full lyrics)**, **no progress bar**, clean glass transport pill (`Prev / Play-Pause / Next`), and **vertical swipe-up drag gesture** to trigger `KeyguardManager.requestDismissKeyguard(...)`.
- **Design System & Typography:** Material 3 dark scheme (`Tehran After Dark`: `#07080B` canvas, `#2DD4BF` turquoise accent, `#F59E0B` amber), bundled **Vazirmatn** fonts (5 weights), vector **Amplitude M** mark (`ic_muse_mark.xml`), RTL-first layout, and dynamic cover-derived accent colors.
- **Cross-Device Sync:** `DeviceSyncManager` registers via `POST /devices`, connects via WebSocket (`POST /realtime/ticket`), and uses Redis-backed REST relay fallback (`POST/GET /devices/commands`, `POST /devices/state`).

## 2. Frontend Features Not Yet on Android (Parity Gaps)
1. **Listening Party & Live Rooms (`PageSocial`, `PagePartyDetail`):** No Party/Room UI, queue voting, or `party.*` / `room.*` WS sync on Android yet.
2. **Offline Track Downloads:** Audio is cached opportunistically via ExoPlayer's `SimpleCache` (500 MB), but there is no user-facing Download button / offline library manager (`Media3 DownloadService`).
3. **Sleep Timer & Equalizer / Playback Speed:** Present on Web (`player.ts`), not yet exposed in Android settings/player sheet.
4. **Playlist Collaboration / Reordering & Sharing:** Basic playlist view/create exists, but drag-reorder and invite/collaborator management are Web-only.
5. **Onboarding Genre/Artist Picker:** Web has `PageGenreOnboarding.vue`; Android goes from OTP → Username + Avatar → Home.

## 3. One UI / Material 3 & Performance Recommendations
- **Lock Screen UX:** On Android 10–15 devices where `SYSTEM_ALERT_WINDOW` isn't granted, prompt users once inside Settings to enable "Display over other apps" if they want instant lock-screen launch without tapping the full-screen intent notification.
- **Signing Hygiene:** `app/build.gradle.kts` enables V1/V2/V3 signing on the debug fallback keystore for CI sideload APKs. Keep using external release keystore env vars (`MUSE_KEYSTORE_PATH`, etc.) for Play Store / production builds.
- **Coil Memory:** Use explicit thumbnail sizes on list rows to minimize decoded bitmap memory on mid-range devices (e.g., Galaxy A12 `SM_A127F`).
