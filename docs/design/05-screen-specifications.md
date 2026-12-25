# MUSE — Phase 3.5: Page & Screen Design Specifications

> **Date:** 2026-12-25  
> **Format Note:** These are **textual, implementation-ready UI specifications** — **no Figma files or visual mockups have been created**.  
> **Working Baseline:** Direction A ("Tehran After Dark": `#07080b`–`#202430`, `--accent: #2DD4BF`, `--accent-warm: #F59E0B`), `docs/design/tokens.md`, `docs/design/components.md`, and `docs/design/03-information-architecture.md`.  
> **Restriction:** Documentation only — **no application source code modified**. No invented backend endpoints.

---

## 1. Screen Inventory & Component Mapping

| # | Screen | Route | Existing Component | Primary Components Used |
|---|---|---|---|---|
| 1 | Login (Phone) | `/auth` | `pages/auth/AuthPage.vue` | `PhoneStep`, `Button`, `Input`, `AuthHeroPanel` |
| 2 | OTP Verification (+ Username) | `/auth` | `pages/auth/AuthPage.vue` | `OTPStep`, `Button`, `Input` |
| 3 | Onboarding | `/onboarding` | `pages/onboarding/PageGenreOnboarding.vue` | Genre chips, `Button`, Skip link |
| 4 | Home | `/` | `pages/app/PageHome.vue` | `HomeGreetingHero`, `FeaturedSection`, `NewReleasesSection`, `PersonalizedSection`, `RecentlyPlayedSection`, `PopularSection`, `Skeleton` |
| 5 | Search & Results | `/search` | `pages/app/PageSearch.vue` | Search `Input`, `NavigationTabs`, `TrackRow`, `AlbumCard`, `ArtistCard`, `EmptyState`, `ErrorState` |
| 6 | Library | `/library` | `pages/app/PageLibrary.vue` | `NavigationTabs`, `TrackRow`, `PlaylistCard`, `EmptyState`, `Dialog` (Create Playlist) |
| 7 | Track Detail | `/track/:id` | `pages/app/PageTrack.vue` | `MusicArtwork`, `Button`, `TrackRow`, Credits list, Share menu, `LyricsView` (P1) |
| 8 | Artist Detail | `/artist/:id` | `pages/app/PageArtist.vue` | Circular hero artwork, Follow `Button`, `TrackRow` (Top Tracks), `AlbumCard` grid |
| 9 | Album Detail | `/album/:id` | `pages/app/PageAlbum.vue` | `MusicArtwork`, Play/Shuffle `Button`, ordered `TrackRow` list |
| 10 | Playlist Detail | `/playlist/:id` | `pages/app/PagePlaylistDetail.vue` | `MusicArtwork`, Play/Shuffle/Edit/Delete `Button`, reorderable `TrackRow` list, `Dialog` |
| 11 | Mini Player | Persistent | `NowPlayingBar.vue` / `MobilePlayer.vue` | `MusicArtwork (xs/sm)`, Play/Pause/Next `Button`, Progress bar, Like, Queue/Lyrics toggles |
| 12 | Full Player | Overlay/Sheet | `FullscreenPlayer.vue` | Ambient tinted backdrop, `MusicArtwork (lg)`, scrubber, transport controls, Mode tabs (`Lyrics` / `Queue`) |
| 13 | Queue | Panel / Tab | `QueuePanel.vue` | Now Playing `TrackRow`, reorderable `QueueItem` list, Clear/Empty state |
| 14 | Lyrics *(P1 polish)* | Tab in Full Player | Unified `LyricsView` *(consolidates 3)* | Plain / Synced / Karaoke mode switcher, centered generous Persian lines (`1.85`) |
| 15 | User Profile | `/user/:id?` | `pages/app/PageUserProfile.vue` | Avatar, Display name, Public playlists grid, Settings CTA (self) |
| 16 | Settings | `/settings` | `pages/app/PageUserSettings.vue` | Locale toggle (`fa`/`en`), Active Sessions list, Privacy toggle, Account Deletion |

---

## 2. Responsive Behavior Matrix

| Tier | Shell & Nav | Mini Player Position | Content Grid / Density | Touch & Scroll |
|---|---|---|---|---|
| **Mobile (`< 640px`)** | Topbar + 3-item **Bottom Nav** (`safe-area-inset-bottom`) | Docked `56px` pill directly **above** Bottom Nav | 2-col card grid; compact rows (`>=44px` height, hide album col) | Vertical scroll, bottom clearance padding (`pb-36`), swipe-down closes Full Player |
| **Tablet (`640–1023px`)** | Topbar + `72px` collapsed rail or Bottom Nav | Floating bottom bar (`64px`) | 3–4 col card grid; balanced row density | Scrollable horizontal tab bars |
| **Desktop (`>= 1024px`)** | Fixed `240px` **Sidebar** + fluid content + Topbar | Full `72px` bottom bar | 4–6 col card grid (max-width `1440px`); full rows with album & `tabular-nums` duration | Hover play buttons, `/` search focus, `Space` play/pause |

---

## 3. UI State Matrix (Across All MVP Screens)

| Screen | Loading State | Empty State | Error State | Success State |
|---|---|---|---|---|
| **Auth / OTP** | Button spinner (width-locked) | Clean focused form | Inline code error (`INVALID_PHONE`, `OTP_INVALID`, `RATE_LIMITED`) | Redirect to `?redirect=` or `/` |
| **Onboarding** | Chip skeletons | N/A (fallback skip visible) | Inline Retry + **Skip to Home** | Toast + navigate `/` |
| **Home** | Section skeletons (`HomeSkeleton`) | Empty sections auto-collapse (zero dead boxes) | Per-section Retry without hiding working sections | Playable tracks ready in 1 tap |
| **Search** | Row/card skeletons | Recent searches (empty query) / "No results" + spelling hint + Explore CTA | Inline Retry banner | Grouped clickable results + URL `?q=` |
| **Library** | List/grid skeletons | Actionable card ("Save songs you love" → Home) | Inline Retry (never `403` logout!) | Optimistic Like/Unlike + Undo toast |
| **Track / Artist / Album / Playlist** | Hero + row skeletons | Empty playlist: "Add tracks from Search" CTA | Branded 404 (missing ID) / Retry (network) | Instant playback, follow/like feedback |
| **Player / Queue / Lyrics** | Subtle spinner on play button | Queue empty prompt; Lyrics unavailable calm message | Inline Retry + Next button on audio error | Smooth playing indicator + `--accent` progress |
| **Profile / Settings** | Form/card skeletons | No public playlists note | Inline validation / Retry | Toast ("Saved", "Session revoked") |

---

## 4. API Data Requirements Per Screen *(Verified Against `backend/internal/app/routes.go`)*

| Screen | Backend Endpoints Used | Status / Gap |
|---|---|---|
| **Login / OTP** | `POST /api/v1/auth/otp/{request,verify,resend,complete}`, `POST /api/v1/auth/refresh` | Exists; fix `MUSE-02` atomic limiter |
| **Onboarding** | Genres (`GET /api/v1/catalog/genres`), preferences/onboarding module routes | Exists; verify cold-start empty state |
| **Home** | `GET /api/v1/home/*` (`home.RegisterHomeRoutes`), `GET /api/v1/tracks/featured`, `GET /api/v1/tracks/new-releases` | Exists; verify cover URL resolution |
| **Search** | `GET /api/v1/search?q=&type=` (alias: `/catalog/search`) | Exists; Persian normalized |
| **Library / Playlists** | `/api/v1/library/*`, `/api/v1/history/*`, `/api/v1/playlist/*` | Exists; note dual history tables (`MUSE-12`) |
| **Track / Album / Artist** | `/api/v1/tracks/:id`, `/api/v1/catalog/{albums,artists}/:id`, `POST/DELETE /api/v1/artists/:id/follow` | Exists; note 3 follow tables (`MUSE-12`) |
| **Player / Stream** | `GET /api/v1/player/tracks/:id`, `GET /api/v1/player/tracks/:id/stream`, `GET /api/v1/player/tracks/:id/cover` | Exists; fix `StreamAdminTrack` redirect (`MUSE-09`) |
| **Lyrics** | `/api/v1/lyrics/*` | Exists (returns 200 nil when absent) |
| **Profile / Settings** | `GET /api/v1/auth/me`, `GET /api/v1/users/:id/profile`, `PUT /api/v1/users/me/profile`, `/api/v1/sessions/*`, `/api/v1/me/deletion-request` | Exists |
| **Missing / Unverified API** | Dedicated **public share-preview Open Graph endpoint** (SSR meta tags for Telegram/Instagram previews of `/track/:id` & `/playlist/:id`) | **Not implemented** — flag for P1 |

---

## 5. Concise Screen-by-Screen Implementation Specs

### 5.1 Authentication Screens (`/auth` — Login & OTP)
- **Layout:** Centered single card (`max-w-[420px]`) on desktop paired with subtle atmospheric Persian hero panel (hidden on mobile).
- **Hierarchy:** Brand mark → Title (`--text-2xl`) → Iranian mobile input (`dir="ltr"`, `tabular-nums`) → primary `#2DD4BF` CTA → 6-digit OTP step (`autocomplete="one-time-code"`, reactive resend timer) → optional username + invite field.
- **A11y:** Auto-focus first input, error announced via `aria-live="polite"`, `--focus-ring` on all fields/buttons.

### 5.2 Onboarding (`/onboarding`)
- **Layout:** Centered generous grid of mood/genre pill cards (`--radius-full` / `--radius-lg`), sticky bottom **Continue** CTA, persistent top-end **Skip for now** link.
- **Spacing:** `p-4 sm:p-6`, `gap-3`. Never traps user on API failure.

### 5.3 Home (`/`)
- **Layout:** Vertical stack inside `AppPageContainer` (`max-w-[1440px]`, dynamic `dir`):
  1. `HomeGreetingHero` (compact spotlight + mood pills)
  2. `FeaturedSection` (hidden when empty)
  3. `NewReleasesSection`
  4. `PersonalizedSection` (auth only)
  5. `RecentlyPlayedSection`
  6. `PopularSection`
- **Density:** Horizontal snap-scroll carousels on mobile; 4–6 column grids on desktop. Artwork `160–200px` (`--radius-lg`).

### 5.4 Search (`/search`)
- **Layout:** Sticky top search bar (`--surface-2`, `--radius-full`, clear button, `dir="auto"`) → horizontal `NavigationTabs` (`All / Tracks / Artists / Albums / Playlists`) → grouped results (top match card + `TrackRow` list + `ArtistCard` / `AlbumCard` row).
- **Rule:** Consolidate `PageSearch.vue` (1,733L) & `SearchOverlay.vue` (1,598L) around shared composables (`MUSE-12`).

### 5.5 Library (`/library`)
- **Layout:** Header + `+ New Playlist` primary button → `NavigationTabs` (`Liked / Playlists / History`) → `TrackRow` list or `PlaylistCard` grid.
- **Rule:** Remove `PagePlaylists.vue` / `PageRecentlyPlayed.vue` orphans once confirmed unused.

### 5.6 Entity Pages (`/track/:id`, `/album/:id`, `/artist/:id`, `/playlist/:id`)
- **Shared Hero Anatomy:** Ambient artwork-tinted gradient top banner → `MusicArtwork` (`180–240px` desktop, `140–180px` centered mobile) → Entity type eyebrow → Title (`--text-3xl`) → Artist/year/count metadata (`tabular-nums`) → Action bar (Primary **Play**, Shuffle, Like/Follow, Share, `⋯`).
- **Body:** Ordered `TrackRow` list (`album` / `playlist`), Top Tracks + Albums (`artist`), Credits + Lyrics teaser (`track`).

### 5.7 Mini Player, Full Player, Queue & Unified Lyrics
- **Mini Player:** Docked bottom (`72px` desktop bar; `56px` mobile pill above Bottom Nav). Thin `2px` `--accent` progress edge along top. Always visible during navigation once a track is loaded.
- **Full Player:** Ambient blurred artwork backdrop → Desktop 2-col (Cover + Controls on start side; **Lyrics / Queue** panel on end side); Mobile vertical stack with swipe-down handle and bottom tab switch (**Artwork / Lyrics / Queue**).
- **Unified Lyrics (`P1`):** Single component replacing `LyricsDisplay`, `SyncedLyrics`, `KaraokeLyrics`. Active line `--text-lyrics-active` (`24px`, `leading: 1.85`), highlighted in `--accent` / subtle `--accent-warm`; tap line seeks audio.

### 5.8 Profile (`/user/:id?`) & Settings (`/settings`)
- **Profile:** Clean avatar + display name + Edit/Settings button (self) + Public playlists grid.
- **Settings:** Single-column grouped cards (`max-w-[720px]`): Language (`fa`/`en` toggles document `dir`), Playback/Privacy, Active Sessions (list + Revoke button, current session badged), Danger Zone (Account Deletion request with confirmation).
