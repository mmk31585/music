# MUSE — Phase 1.4: UI/UX & Product Experience Audit

> **Date:** 2026-12-25  
> **Target:** `frontend/` (`music-frontend`, `main` @ `397751a`) & `docs/MUSE_SEARCH_SPEC.md`.  
> **Production URL:** `https://music-frontend-umber-delta.vercel.app/`  
> **Methodology & Honesty Note:** This audit is based on **static code inspection** of routes, pages, components, CSS tokens, player modules, and existing specs inside this workspace. **Live browser rendering, visual screenshots, and user-testing sessions were NOT executed** in this offline sandbox environment. No user-research findings are fabricated; live visual/perceptual items are explicitly marked as **Requires Live Verification**.

---

## 1. Overall UX Assessment

MUSE has an **ambitious, feature-rich product surface** (50 `.vue` files under `src/pages/app/`, 28 player components, rich dark-mode-first Persian RTL design system with Vazirmatn font and semantic tokens in `src/assets/css/main.css`), and its **Home page (`PageHome.vue`)** already has a thoughtful, calm structure (greeting hero → featured → new releases → personalized → recently played → popular → discovery CTA).

However, the **product experience is currently held back by five systemic UX risks**:
1. **Broken auth/permission UX:** Any HTTP `403` forcibly logs the user out with a misleading "Session expired" toast (`request-factory.ts:116-129`); transient errors in `auth-guard.ts:57-59` bounce users to login.
2. **Scope sprawl vs. core polish:** Core streaming sits beside live rooms, listening parties, music clubs, music videos, AI mood explorer, AI playlist generator, gamification, contributions, creator dashboard, and subscriptions — creating navigation clutter and uneven maturity.
3. **Duplicated UI & orphaned flows:** Two competing home-section directories (`components/music/home/*` vs `pages/app/home/*`), 3 orphaned pages (`PagePlaylists.vue`, `PageRecentlyPlayed.vue`, `PageBrowse.vue`), and overlapping player/lyrics components (`28` files in `components/music/player/`).
4. **Hardcoded RTL & mixed-language leakage:** `PageHome.vue:3` hardcodes `dir="rtl"` even if locale switches to `en`; route titles (`router/routes/app.ts`) and screen-reader announcements (`router/index.ts:47`) are hardcoded English; `auth-guard.ts` shows English toasts while `request-factory.ts` shows Persian toasts.
5. **Visual identity too close to Spotify:** Dark `#090909` + emerald `#10b981` primary accent (`src/assets/css/main.css:44`, `vite.config.ts:41`) risks looking like a Spotify clone instead of owning a distinct Persian music identity.

---

## 2. Core User Journey Diagrams

### 2.1 First Visit → Onboarding → First Playback
```mermaid
flowchart LR
    A["First Visit (/)"] --> B{"Guest or Auth?"}
    B -->|Guest| C["PageHome.vue\n(Featured, New, Popular,\nGuest Recently Played)"]
    B -->|Auth Click / CTA| D["/auth (AuthPage.vue)\nPhone → OTP → Username"]
    D --> E["Genre Onboarding\n(PageGenreOnboarding.vue\n2,139 lines)"]
    E --> F["Home (Personalized)"]
    C --> G["Play Track"]
    F --> G
    G --> H{"Audio Ready?"}
    H -->|Yes| I["NowPlayingBar / FullscreenPlayer"]
    H -->|Timeout > 1.5s*| J["Playback Error (*FE-H02 risk)"]
```

### 2.2 Discovery → Search → Library / Playlist
```mermaid
flowchart LR
    HOME["Home (/)"] --> SEARCH["Search (/search)\n(PageSearch.vue 1,733L)\nor SearchOverlay (1,598L)"]
    SEARCH --> TRACK["/track/:id (PageTrack.vue)"]
    SEARCH --> ARTIST["/artist/:id (PageArtist.vue)"]
    SEARCH --> ALBUM["/album/:id (PageAlbum.vue)"]
    TRACK --> PL["/playlist/:id (PagePlaylistDetail.vue)"]
    LIB["/library (PageLibrary.vue 2,335L)\n(redirects /playlists & /recently-played)"] --> PL
```

---

## 3. Page-by-Page & Journey Audit

| Journey / Screen | Evidence | Verified Strength | Verified Friction / Risk | Severity |
|---|---|---|---|---|
| **Auth / OTP Login** (`/auth`) | `AuthPage.vue`, `stores/user-auth.ts:135-141` | Clean phone → OTP → username flow; has component tests (`OTPStep.test.vue`, `PhoneStep.test.vue`). | `otpSecondsRemaining` uses non-reactive `Date.now()` inside `computed()`. English route title `'Login'`. | Medium |
| **Genre Onboarding** | `PageGenreOnboarding.vue` (2,139 lines) | Dedicated onboarding route for cold-start taste capture. | Very large single file suggests complex multi-step UI; verify mobile skip/back ergonomics live. | Medium |
| **Home Discovery** (`/`) | `PageHome.vue:1-147` | Clear vertical rhythm; hides empty featured section; supports guest history; uses `$t(...)` for CTA strip. | Hardcodes `dir="rtl"` (`line 3`) breaking LTR English mode; uses `transition-all` (`line 52`); parallel unused `pages/app/home/` (12 files) creates drift. | Medium |
| **Search & Browse** (`/search`, `/browse`, `/discover`) | `router/routes/app.ts:15-30`, `PageSearch.vue` (1,733L), `SearchOverlay.vue` (1,598L) | `/discover` redirects to `/search`; unified search spec exists (`docs/MUSE_SEARCH_SPEC.md`). | Two huge parallel search UIs (`PageSearch` + `SearchOverlay`); `/browse` reuses `PageSearch.vue` while `PageBrowse.vue` is orphaned (0 refs). | High |
| **Library & Playlists** (`/library`, `/playlist/:id`) | `PageLibrary.vue` (2,335L), `PagePlaylistDetail.vue` (1,463L), `app.ts:75-100` | Consolidated entry point (`/playlists` & `/recently-played` redirect to `/library`). | `PagePlaylists.vue` & `PageRecentlyPlayed.vue` are orphaned (0 refs). Heavy 2,335-line single page risks sluggish tab switching on mobile. | Medium |
| **Core Entity Pages** (`/track/:id`, `/album/:id`, `/artist/:id`) | `PageTrack.vue` (1,370L), `PageAlbum.vue`, `PageArtist.vue` | Dedicated routes exist for all three core entities. | Hardcoded English `meta.title` values (`'Track'`, `'Album'`, `'Artist'`). Live visual hierarchy & mobile CTAs **require live inspection**. | Low |
| **Player Experience** (Mini, Full, Mobile, Queue, Lyrics) | `components/music/player/` (28 files), `FullscreenPlayer.vue` (2,032L), `stores/player.ts` (1,160L) | Deep feature set: queue, shuffle, repeat, crossfade, sleep timer, karaoke/synced lyrics, PiP, ambient/theatre modes, keyboard shortcuts. | `hasPrevious` broken at `0:00` (`player.ts:192`); `play(src)` restarts paused track (`audio-engine.ts:190`); `28` overlapping files incl. 3 lyrics components (`LyricsDisplay`, `SyncedLyrics`, `KaraokeLyrics`). | High |
| **Auth / Permission Redirects** | `request-factory.ts:116-129`, `auth-guard.ts:47-61` | Protects admin & gated routes. | Any `403` kicks the user out claiming "session expired"; transient permission API failures redirect to login. | **Critical** |
| **Profile & Settings** (`/user/:id?`, `/settings`) | `PageUserProfile.vue` (2,191L), `PageUserSettings.vue` | Dedicated profile + settings + reports + deletion-request flows. | `PageUserProfile.vue` is 2,191 lines; likely mixes profile viewing, editing, social, stats, and tabs in one file. | Medium |
| **Social / Creator / AI / Gamification** | `PageSocial`, `PageRoomLive`, `PagePartyDetail`, `PageClubsBrowse`, `PageCreatorDashboard`, `PageGamification`, `PageAIMoodExplorer`, `PageAIPlaylistGenerator` | Broad ecosystem vision for community & creator economy. | High product sprawl for closed beta; live-room/WS features degrade to 5s polling on Vercel; creator dashboard stats note in `STATE.md` warns artist↔user link is missing (shows zeros). | High |

---

## 4. Design System & Accessibility Observations

| Dimension | Verified Evidence | Finding |
|---|---|---|
| **Token Architecture** | `frontend/src/assets/css/main.css` (2,342 lines) | **Strength:** Well-structured Tailwind v4 `@theme` + `@theme inline` tokens, self-hosted Vazirmatn font, dark-mode default, radius/shadow/motion scale. |
| **Focus Visibility** | `grep` across `frontend/src/` | **`186` occurrences** of `outline: none` / `outline-none`. High risk of invisible keyboard focus rings (requires targeted audit to confirm which lack `focus-visible` replacements). |
| **Motion Hygiene** | `grep` across `frontend/src/` | **`65` occurrences** of `transition-all` / `transition: all` (incl. `PageHome.vue:52`), despite `prefers-reduced-motion` being well adopted (`99` occurrences). |
| **Empty & Loading States** | `grep` across `pages/app/` | `73` Skeleton usages vs only `17` EmptyState usages across `50` app pages — suggests many secondary pages lack intentional empty states with clear recovery CTAs. |
| **Bilingual / RTL Consistency** | `PageHome.vue:3`, `router/routes/app.ts`, `router/index.ts:41,47`, `auth-guard.ts:31-55`, `request-factory.ts:121,224` | Hardcoded `dir="rtl"` on Home; English-only route titles & screen-reader announcements; mixed Persian/English toast errors. |
| **Visual Brand Identity** | `main.css:44` (`#10b981`), `vite.config.ts:41` (`#090909`) | Emerald-on-near-black closely echoes Spotify's signature look rather than a distinct Persian music brand. |

---

## 5. Product Differentiation Opportunities (Beyond Copying Spotify)

### Essential Core Differentiators (High Value, Focused Scope)
1. **Persian-First Musical Discovery:** Curate by **mood, poetry/era, dastgah/maqam, and Iranian cultural moments** (Yalda, Nowruz, late-night Tehran, acoustic sessions) rather than generic Western genre buckets.
2. **Poetry & Lyrics-Forward Player:** Promote synced/karaoke lyrics to a signature interaction — word/line sharing cards with Persian typography (Nastaliq/Vazirmatn editorial cards) for Instagram/Telegram stories.
3. **Transparent Cold-Start Experience:** Let guests play curated tracks immediately and visually explain *why* something is recommended ("Because you listened to X") with one-tap taste tuning.

### Optional Future Bets (Defer Until Core Streaming Is Rock-Solid)
- **Live Listening Rooms / Parties / Clubs:** Hide behind feature flags or a dedicated "Community" beta tab until persistent WebSocket hosting replaces Vercel 5s polling.
- **Gamification (XP/Badges/Challenges):** Keep lightweight and non-intrusive; avoid cluttering core playback navigation.
- **Creator Ownership Portal:** Complete the missing artist↔user ownership schema link (`STATE.md`) before promoting `PageCreatorDashboard.vue`.

---

## 6. 15 Most Valuable UX Improvements (Prioritized Backlog)

| # | Priority | Screen / Journey | Problem | User Impact | Evidence | Recommended Improvement |
|---|---|---|---|---|---|---|
| 1 | **P0** | Global Auth / Error Handling | Any HTTP `403` logs the user out with "Session expired". | Unexpectedly kicked out when hitting restricted content. | `request-factory.ts:116-129` | Separate permission-denied (`403`) toast/UI from real session-revoked errors. |
| 2 | **P0** | Auth Guard / Navigation | Transient error in `getMyAccess()` redirects to `/auth`. | Flaky network looks like a forced logout. | `auth-guard.ts:47-61` | Cache permissions and render an inline retry error state instead of redirecting. |
| 3 | **P0** | Playback Reliability | `1500` ms default Axios timeout risks failing play/metadata calls on cold start. | Broken playback feel on first click / mobile networks. | `plugins/client/client.ts:4` | Raise default timeout to `15000–30000` ms + clear inline retry UI on audio errors. |
| 4 | **P1** | Player Controls | `hasPrevious` returns `currentTime > 0` when shuffle is off. | Previous button disabled at `0:00` even when a previous track exists. | `stores/player.ts:192-195` | Update condition to `_currentTrackIndex > 0 \|\| currentTime > 0`. |
| 5 | **P1** | Player Controls | `audioEngine.play(src)` resets `currentTime = 0` when called with same `src`. | Resuming playback can accidentally restart a track from the beginning. | `audio-engine.ts:190-198` | Only reset `currentTime` on explicit replay/restart. |
| 6 | **P1** | Initial Load / Performance | `1.7 MB` main JS bundle slows first meaningful interaction. | Sluggish startup on mobile & slower networks. | `dist/assets/index-yLxO8Idr.js` | Code-split vendors & lazy-load heavy admin/editor/player views. |
| 7 | **P1** | Information Architecture | Too many experimental surfaces exposed next to core streaming (social, AI, video, clubs, creator, gamification). | Overwhelming navigation and uneven feature polish. | `router/routes/app.ts` (50 app `.vue` files) | Streamline primary nav to **Home, Search, Library**; group secondary beta features cleanly. |
| 8 | **P1** | Bilingual / RTL | Hardcoded `dir="rtl"` on Home; English route titles, announcer & guard toasts; hardcoded Persian error strings. | Broken LTR English experience and inconsistent voice. | `PageHome.vue:3`, `app.ts`, `router/index.ts:41-47`, `auth-guard.ts` | Drive `dir`, page titles, route announcements, and all toasts via `vue-i18n`. |
| 9 | **P1** | Keyboard Accessibility | `186` occurrences of `outline: none` / `outline-none` across `src/`. | Keyboard users can lose track of focus position. | `grep` in `frontend/src/` | Audit and replace with accessible `:focus-visible` ring tokens. |
| 10 | **P2** | Search Consistency | Two large parallel search UIs (`PageSearch.vue` 1,733L + `SearchOverlay.vue` 1,598L) plus orphaned `PageBrowse.vue`. | Inconsistent search interactions & doubled maintenance. | `frontend/src/pages/app/`, `components/music/catalog/` | Unify around shared search results/state composables and delete orphaned pages. |
| 11 | **P2** | Codebase / UX Hygiene | Duplicate home sections (`pages/app/home/` vs `components/music/home/`) & orphaned pages (`PagePlaylists`, `PageRecentlyPlayed`, `PageBrowse`). | Risk of editing the wrong component / visual drift. | `ls` + `grep` verification | Audit & archive/remove unused duplicates after confirming zero dynamic imports. |
| 12 | **P2** | Player Complexity | `28` player components incl. 3 lyrics components (`LyricsDisplay`, `SyncedLyrics`, `KaraokeLyrics`). | Inconsistent lyrics & mini-player transitions. | `components/music/player/` | Consolidate into one unified Lyrics experience with mode toggle (Plain / Synced / Karaoke). |
| 13 | **P2** | Feedback & Empty States | Sparse `EmptyState` usage (`17` vs `73` Skeleton usages across `50` pages). | Dead-end blank lists for new users with empty libraries/playlists. | `grep` in `pages/app/` | Add action-oriented empty states ("Explore Persian classics", "Create your first playlist"). |
| 14 | **P2** | Motion Polish | `65` occurrences of `transition-all` / `transition: all`. | Layout thrash / janky hover & modal transitions. | `PageHome.vue:52`, `grep` in `src/` | Replace with explicit `transform`, `opacity`, `color`, `background-color` transitions. |
| 15 | **P3** | Brand Differentiation | Dark `#090909` + emerald `#10b981` closely resembles Spotify. | Weak visual differentiation in a crowded category. | `main.css:44`, `vite.config.ts:41` | Explore a distinctive Persian-inspired accent palette (e.g., turquoise/lapis/amber) and poetic lyric-share cards as a brand signature. |

---

## 7. Items Requiring Live Browser Verification (Not Executed Offline)

- Mobile/tablet/desktop visual overflow, safe-area padding, and sticky bottom player bar clearance (`320px–1440px`).
- Live contrast ratios (WCAG AA) for muted secondary text on dark surfaces.
- Actual API latency, empty-state rendering for a brand-new user account, and perceived playback start time on `https://music-frontend-umber-delta.vercel.app/`.
- iOS Safari / Android Chrome lock-screen Media Session controls and background playback behavior.
