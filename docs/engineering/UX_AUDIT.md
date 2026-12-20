# MUSE UX & UI Audit

Date: 2026-12-20. Scope: Consumer journeys + full Admin Panel (`frontend/src/`).

## 1. Core Consumer Journeys Audited & Fixed
1. **Phone + OTP Auth & Legal (`/auth`, `/privacy`)**:
   - Unified on Phone+OTP with username-only profile completion (`ProfileSetupStep.vue`).
   - Fixed 360px mobile OTP box clipping, bound `:aria-label`, autofocus + WebOTP abort cleanup, `?status=`/`?redirect=` handling, and added `PrivacyPage.vue` (`/privacy`).
2. **Onboarding (`/onboarding/genres`)**:
   - Localized all 25+ genres to Persian (`utils/genre.ts`), added artist-following step wired to `POST /onboarding/genres` + `POST /artists/:id/follow`, removed silent default-genre pollution on Skip, and added reactive equalizer + `prefers-reduced-motion` support.
3. **App Shell & Navigation (`LayoutMusicApp`, `MusicSidebar`, `MusicAppHeader`, `MobileBottomNav`, `MobileNavPanel`, `MusicRightPane`)**:
   - Bento-box floating frosted panels on desktop, Spotify-style visual artwork grid under Library, Profile → Settings nesting, fixed invalid nested `<button>` in `MobileNavPanel`, replaced `bg-gray-950` in `MobileBottomNav` with frosted tokens + `safe-area-inset-bottom`, and localized all labels to Persian RTL.
4. **Home, Search, Track & Artist (`PageHome`, `PageSearch`, `SearchOverlay`, `PageTrack`, `PageArtist`)**:
   - Fixed `useHome()` shared state, Zod schema mismatches, `HomeGreetingHero` greeting + `?mood=` wiring, `PageSearch` inline search bar + playlists tab + `?genre=`, `SearchOverlay` `/playlist/:id` route + symmetric `history.pushState`/`popstate`, and rebuilt `PageTrack` + `PageArtist` in Persian RTL.
5. **Global Player, Fullscreen Player, Queue & Devices (`PlayerRegion`, `NowPlayingBarRoot`, `FullscreenPlayer`, `MobilePlayer`, `MobileBottomSheet`, `DevicePicker`)**:
   - Unified on `FullscreenPlayer.vue` (removed `ExpandedPlayer` / `classic-view` split), synced `setRepeatMode`, fixed `dir="ltr"` on seekbars/transports, fixed `MobileBottomSheet` fake `liked` state, exposed `artistId`/`albumId` in `PlaybackTrack`, removed non-functional `audioQuality` cycler, and redesigned `DevicePicker.vue`.
6. **Library, Profile & Settings (`PageLibrary`, `PageUserProfile`, `PageUserSettings`, `ConnectedDevices`)**:
   - Fixed single-device logout (`store.logout()` instead of `revokeAllSessions(true)`), added playlist delete confirmation dialog, preserved `preferences` JSON across Settings & Profile customization, replaced `'—'` placeholder stats, and added touch-visible play overlays.

## 2. Admin Panel UX & Contract Audit (Resolved in `T-12`–`T-17`)
- **Before**: 0/41 admin files had `dir="rtl"`; all used English headings/labels and legacy `spotify`/`aurora`/`text-slate-*`/`min-h-screen`/`pb-32` tokens; multiple screens called non-existent endpoints (`/admin/analytics/stats`, `/admin/cache/stats`), had broken Vue bindings (`label="{{ $t(...) }}"`, `:closable="deleting!"`, `.trim!()`), or silently failed on Go `null` slices / `cleared_fields` / `lrc` type mismatches.
- **After**:
  - `LayoutAdmin.vue`, `AdminSidebar.vue`, `AdminTopbar.vue`, and all shared primitives (`AdminSectionHeader`, `AdminStatCard`, `AdminEmptyState`, `AdminDeleteConfirm`, `AdminAudioPreview`) converted to Persian RTL frosted bento-box design with `>=44px` touch targets, `toPersianDigits()`, and `prefers-reduced-motion: reduce`.
  - All 21 admin pages and form/review dialogs audited against backend handlers and refactored consistently.

## 3. Remaining Known UX Gaps (Out of Scope / Deferred)
- `AlbumCard.vue` (`tracks`) and `ArtistCard.vue` (`Artist`) still contain minor English metadata labels.
- `LyricsDisplay.vue`, `KaraokeLyrics.vue`, and `AddToPlaylistDialog.vue` still contain some English strings.
- `PageAdminSettings.vue` and `PageAdminSubscriptions.vue` display honest read-only / current-user scopes because backend lacks admin-wide settings & subscription-management endpoints.
