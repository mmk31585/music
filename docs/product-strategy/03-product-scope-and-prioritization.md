# MUSE — Phase 2.3: Product Scope & Feature Prioritization

> **Date:** 2026-12-25  
> **Grounded In:** `01-product-strategy.md`, `02-target-audience-and-personas.md`, and Phase 1 audits (`docs/audit/01`–`06`).  
> **Estimation Policy:** Qualitative assessments only (Low / Medium / High). No manufactured ROI numbers or invented engineering hours.

---

## 1. Complete Feature Inventory & Prioritization Matrix

| Feature | Current Status (Phase 1) | Primary User Need (S1/S2) | Key Known Issue / Gap | Priority |
|---|---|---|---|---|
| **Authentication (Phone+OTP, JWT, Sessions)** | Implemented, needs fixes | Frictionless login | `403` forces logout (`MUSE-03`); dual token storage (`MUSE-04`); `?token=` broad (`MUSE-05`); non-atomic rate limit (`MUSE-02`) | **P0** |
| **Music Playback (Audio Stream, Controls)** | Implemented, minor bugs | Reliable play/pause/seek/next/prev | `1500` ms Axios timeout (`MUSE-08`); `hasPrevious` at `0:00` & `play(src)` restart (`MUSE-13`); `StreamAdminTrack` skips redirect (`MUSE-09`) | **P0** |
| **Queue** | Implemented & unit-tested | Manage upcoming tracks | Verify live drag/reorder edge cases | **P0** |
| **Home (Discovery Feed)** | Implemented, needs polish | Fast "press play" discovery | Hardcoded `dir="rtl"`, `transition-all`, duplicate `pages/app/home/` | **P0** |
| **Unified Search (Persian + English)** | Implemented, needs polish | Find a song despite spelling variants | Split across `PageSearch.vue` (1,733L) & `SearchOverlay.vue` (1,598L) | **P0** |
| **Track / Artist / Album Pages** | Implemented, needs polish | Explore entity & start playback | English route titles; live visual QA needed | **P0** |
| **Library (Liked Tracks & History)** | Implemented, needs polish | Save favorites & replay history | `PageLibrary.vue` (2,335L); dual play-history tables (`MUSE-12`) | **P0** |
| **Playlists (CRUD)** | Implemented, needs polish | Organize personal listening | Orphaned `PagePlaylists.vue`; verify concurrent position race | **P0** |
| **Uploads (Invite-gated Beta)** | **Broken (race/PK bug)** | Supply owned catalog tracks | `upload.CreateDraft` colliding PK & non-tx slot race (`MUSE-01`) | **P0** *(beta supply)* |
| **Core Admin (Tracks / Users)** | Implemented, needs fixes | Moderate beta content & users | Dead `RegisterPrivateRoutes` (`MUSE-11`); `StreamAdminTrack` proxy (`MUSE-09`); `cacheadmin`/`moderation` untested | **P0** *(ops)* |
| **Lyrics (Plain / Synced / Karaoke)** | Partially implemented | Read & savor Persian poetry | 3 overlapping frontend lyrics components; live sync unverified | **P1** |
| **Onboarding (Genre Picker)** | Partially implemented | Cold-start taste capture | `PageGenreOnboarding.vue` (2,139L); must be 1-tap skippable | **P1** |
| **Sharing (Track / Playlist / Lyric Cards)** | Partial / basic links | Share song or poetic line 1-to-1 | Guest deep-link preview & branded lyric cards needed | **P1** |
| **PWA Install & Caching** | Implemented | Fast mobile web repeat access | `1.7 MB` main JS bundle (`MUSE-08`) hurts install/load | **P1** |
| **Recommendations (Personalized / Similar)** | Partially implemented | Discover next favorite song | Depends on clean play-history data; live quality unverified | **P1** |
| **User Profile & Account Lifecycle** | Implemented, needs polish | Manage account/settings/deletion | `PageUserProfile.vue` (2,191L) needs decomposition | **P1** |
| **Notifications (In-app)** | Implemented (backend verified) | Stay aware of key actions | WS degrades to 5s polling on Vercel | **P2** |
| **Music Exploration / Mood Pages** | Implemented / sprawling | Browse moods/curated hubs | Consolidate into clean Home/Search entry points | **P2** |
| **Offline Playback (Audio Cache)** | Partial scaffold (`services/offline/`) | Listen on subway/poor signal | Storage quota, licensing/rights, encryption, mobile support | **P2** |
| **Collaborative Playlists** | Schema migration exists (`000082`) | Co-curate playlists with friends | Low priority until solo playlists are rock-solid | **P2** |
| **Social (Clubs, Live Rooms, Parties)** | Partially implemented | Synchronous group listening | Persistent WS unsupported on Vercel (5s polling fallback) | **Not Now** |
| **Gamification (XP, Badges, Challenges)** | Implemented (modules/pages) | Engagement loops | Distracts from core listening focus before PMF | **Not Now** |
| **AI Mood Explorer / AI Playlist Generator** | Pages exist | Prompt-based playlists | High external cost/complexity; needs catalog & eval baseline | **Not Now** |
| **Creator Dashboard / Revenue / Tips** | Partially implemented | Artist analytics & earnings | Artist↔user ownership link missing (`STATE.md`); payments out of scope | **Not Now** |
| **Music Videos** | Modules/pages exist | Watch video content | Heavy storage/bandwidth cost; off-strategy for audio-first MVP | **Not Now** |
| **Native Android / iOS Store Release** | Local unpushed Capacitor Android | App-store presence | `cleartext: true`, unpushed commits, background audio QA pending | **Not Now** |

---

## 2. Feature Dependency Map

```mermaid
flowchart TD
    INFRA["Infra & Security Base\n(Secrets, CI/CD, Vercel Config,\nAtomic Rate Limiter)"] --> AUTH["Auth & Sessions\n(Phone+OTP, 403 fix, Timeout)"]
    AUTH --> UPLOAD["Uploads & Core Admin\n(MUSE-01 tx/PK fix, Storage)"]
    UPLOAD --> CATALOG["Catalog\n(Tracks, Artists, Albums)"]
    CATALOG --> SEARCH["Unified Search\n(Persian Normalization)"]
    CATALOG --> PLAY["Player & Queue\n(Range/Redirect, Controls)"]
    PLAY --> LIB["Library & Playlists\n(Likes, History, CRUD)"]
    LIB --> REC["Recommendations\n(Requires clean listening history)"]
    PLAY --> LYRICS["Unified Lyrics\n(ML Whisper + Plain/Synced)"]
    LYRICS --> SHARE["Lyric Cards & Deep Links\n(Brand Differentiator)"]
    CATALOG --> OFFLINE["Offline Playback\n(Needs rights + quota rules)"]
    WS["Dedicated WS Host\n(Non-Vercel)"] --> SOCIAL["Live Rooms / Clubs / Parties"]
```

---

## 3. User Value vs. Engineering Cost (Qualitative)

| Feature | User Value | Strategic Importance | Complexity | Tech Risk | Op Cost |
|---|---|---|---|---|---|
| **Auth / `403` / Rate-Limit Fixes** | High | Critical (trust) | Low–Medium | Low | Low |
| **Player Bugs & Timeout Fix** | Very High | Critical (core loop) | Low | Low | Low |
| **Bundle Split (`1.7 MB` → smaller)** | High | High (mobile networks) | Medium | Low–Medium | Low |
| **Upload `CreateDraft` Tx/PK Fix** | High (beta supply) | Critical (catalog) | Low | Low | Low |
| **Unified Lyrics + Shareable Cards** | High (S2 wedge) | **Very High (differentiator)** | Medium | Low–Medium | Low |
| **i18n / RTL / `:focus-visible` Polish** | Medium–High | High (quality) | Medium | Low | Low |
| **Play-History / Follow Consolidation** | Low (user-invisible) | High (tech health) | Medium–High | Medium | Low |
| **Offline Audio Playback** | High | Medium | High | High | Medium |
| **Live Rooms / Listening Parties** | Unproven | Low near-term | High | High | High (WS infra) |
| **Payments / Creator Revenue** | Unproven | Low near-term | High | High | High (compliance) |

---

## 4. MVP Scope Definition

- **Must Include (Fix & Ship):** Auth (Phone+OTP + session hardening), reliable Player + Queue, calm Home, Unified Persian/English Search, Track/Artist/Album pages, Library + solo Playlists, invite-gated Uploads (post-`MUSE-01`), core Admin track/user tools.
- **Must Improve Rather Than Rebuild:** `PageHome.vue` (remove hardcoded `dir="rtl"` & `transition-all`), `request-factory.ts` (fix `403` & timeout), `audio-engine.ts` & `player.ts` (`hasPrevious`, `play(src)`), `PageSearch.vue` (consolidate), `PageLibrary.vue` (empty states & performance), `vite.config.ts` (code splitting).
- **Postpone (P1/P2):** Unified Lyrics polish & lyric-share cards (top fast-follow), Recommendations tuning, Onboarding simplification, Offline playback, Collaborative playlists.
- **Remove / Clean Up:** Dead `player.RegisterPrivateRoutes`, dead passwordless `auth.Service.Login`, orphaned `PagePlaylists.vue` / `PageRecentlyPlayed.vue` / `PageBrowse.vue`, duplicate `pages/app/home/` (after confirming zero imports), broken root `vercel.json` cron & stale workflows.
- **Validate Before Building More:** Zero-result search rate, lyrics open rate, share intent, and whether Closed Beta users actually want social rooms or creator dashboards.

---

## 5. Release Boundaries

| Release | Included Scope | Gate / Prerequisite |
|---|---|---|
| **1. Internal Release** | Core MVP with `MUSE-01`, `MUSE-02`, `MUSE-03`, `MUSE-08` timeout, `MUSE-11` fixed | `go test -race` + `typecheck` + `build-only` green |
| **2. Closed Beta (Web/PWA)** | Full MVP + basic Lyrics + Onboarding (skippable) + invite codes + working CI | Historical secret rotation done (`MUSE-06`), Vercel topology confirmed (`MUSE-07`), core Playwright E2E green |
| **3. Public Web Launch** | Closed Beta + bundle split + `HttpOnly` refresh cookie (`MUSE-04`) + `?token=` restriction (`MUSE-05`) + shareable lyric cards + a11y pass | Zero critical axe issues, Lighthouse mobile baseline measured, Neon backup/restore drill completed |
| **4. Android & iOS** | Proven Web/PWA core wrapped in Capacitor (push notifications, background playback, release signing) | Push/resolve Android commits, disable `cleartext`/`allowMixedContent` in release builds, real-device QA |
| **5. Desktop** | PWA install only (no Electron/Tauri) | Revisit only if user demand emerges post-Public Web |

---

## 6. Definitive MVP Feature List (Closed Beta) & Why Each P0 Is Necessary

1. **Phone+OTP Auth & Stable Sessions (`MUSE-02`, `MUSE-03`):** Without reliable, abuse-protected login that doesn't randomly log users out on `403`, nobody can complete a session.
2. **Reliable Audio Streaming & Player Controls (`MUSE-08`, `MUSE-09`, `player.ts`):** Playback *is* the product — timeouts, broken Previous, or track restarts destroy trust on first tap.
3. **Queue Management:** Continuous listening without manual track-picking is the baseline expectation for any music player (vs. downloading loose MP3s).
4. **Home Discovery Feed:** Gives new/returning users an immediate 1-tap path to start listening with zero blank screens.
5. **Unified Persian/English Search:** Solves the core JTBD ("find a specific song regardless of Persian spelling/ZWNJ").
6. **Track / Artist / Album Pages:** Provides the essential structural context and navigation graph of a music catalog.
7. **Library & Solo Playlists:** Creates personal ownership, repeat listening habits, and switching cost (why MUSE beats Telegram folders).
8. **Invite-Gated Uploads (`MUSE-01` fixed):** Required to populate MUSE's user-owned catalog safely without race conditions.
9. **Core Admin Track/User Management (`MUSE-11` fixed):** Required to curate beta quality, moderate content, and manage invite-only users safely.
