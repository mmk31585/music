# MUSE — Phase 3.4: Core User Flows & Interaction Design

> **Date:** 2026-12-25  
> **Scope:** Approved **Closed Beta MVP** flows only (no postponed social rooms, gamification, AI generators, payments, or native store flows).  
> **Grounded In:** `docs/product-strategy/04-muse-mvp-prd.md`, `docs/design/02-design-system.md`, `docs/design/03-information-architecture.md`.  
> **Restriction:** Documentation only — **no application code modified**.

---

## 1. Registration, Login & OTP Verification (Flows 1 & 2)

- **Goal:** Sign in or create an account in minimal steps using an Iranian mobile number (`+989XXXXXXXXX`).
- **Entry Point:** `/auth` (direct, Avatar menu, or auth-gated action like Like/Playlist with `?redirect=`).
- **Preconditions:** `AUTH_PHONE_OTP_ENABLED=true`.
- **Happy Path:** Enter mobile → normalize digits (Persian/Arabic→ASCII) → `POST /auth/otp/request` → 6-digit OTP input (auto-advance + paste support) → `POST /auth/otp/verify` → returning user redirects immediately; new user picks username (+ invite code if gated) → `POST /auth/otp/complete`.
- **Alternative / Edge Cases:** Resend OTP after reactive countdown reaches `0` (edit phone link available); closing tab mid-flow restores safe step state without losing flow context.
- **Errors:** `INVALID_PHONE` (inline hint), `OTP_INVALID` (shake + remaining attempts), `OTP_EXPIRED` (prompt resend), `RATE_LIMITED` (`Retry-After` timer), `SMS_TEMPORARILY_UNAVAILABLE` (retry button), `INVITE_REQUIRED` (show invite field), `ACCOUNT_SUSPENDED` (clear support message).
- **Loading / Feedback / A11y:** Button spinner preserves width; OTP inputs use `inputmode="numeric"`, `autocomplete="one-time-code"`, `aria-label` per digit or single accessible masked input; `--focus-ring` visible; countdown updates every second (**fixes non-reactive `otpSecondsRemaining`**).

```mermaid
flowchart TD
    A["/auth: Enter Mobile"] --> B{"Valid +98?"}
    B -->|No| B1["Inline Hint: INVALID_PHONE"]
    B -->|Yes| C["POST /auth/otp/request"]
    C -->|429 / 503| C1["Show Retry-After / Retry CTA"]
    C -->|200| D["6-Digit OTP Step + Reactive Countdown"]
    D -->|Wrong Code| D1["Inline Error + Remaining Attempts"]
    D -->|Resend Ready| C
    D -->|Valid| E{"New User?"}
    E -->|No| F["Redirect to ?redirect= or /"]
    E -->|Yes| G["Username (+ Invite Code if gated)"]
    G --> H["/onboarding (Skippable)"]
```

---

## 2. New User Onboarding & Returning User Experience (Flows 3 & 4)

- **Flow 3 — Onboarding:**
  - **Entry:** Right after new-user OTP completion (`/onboarding`).
  - **Happy Path:** Select 1+ genres/moods → **Continue** → personalized `/` loads immediately.
  - **Alternative:** **Skip for now** button always visible at top-end (1 tap straight to `/`).
  - **Error / Loading:** If genre list fails to load, offer **Retry** + **Skip to Home** (never trap user on onboarding).
- **Flow 4 — Returning User:**
  - **Entry:** Opens `/` or deep link.
  - **Happy Path:** Session silently restores from refresh token; Home loads Greeting Hero + Recently Played + Personalized; Mini Player restores last track paused (never auto-plays without user gesture).
  - **Critical Fix:** Standard HTTP `403` **never** destroys session (`MUSE-03`); transient `getMyAccess()` failure shows inline retry (`MUSE-10`).

---

## 3. Home Music Discovery (Flow 5)

- **Goal:** Start listening within 1–2 taps.
- **Entry:** `/` (`app.home`).
- **Happy Path:** Greeting Hero → Featured (hidden when empty) → New Releases → Personalized (auth only) → Recently Played → Popular. Tap card Play button → plays immediately without leaving Home; tap card title → opens entity page.
- **Loading / Empty / Error:** Geometry-matched skeletons; empty sections collapse cleanly; section-level API error shows subtle inline Retry without breaking the rest of Home.
- **RTL / A11y:** Respects active locale (`dir="rtl"` for `fa`, `dir="ltr"` for `en` — removes hardcoded `dir="rtl"` on `PageHome.vue:3`).

---

## 4. Unified Search (Flow 6)

- **Goal:** Find any track, artist, album, or playlist regardless of Persian/Arabic letters, ZWNJ, or English spelling.
- **Entry:** `/search` nav item (or `/` keyboard shortcut on desktop).
- **Happy Path:** Focus input (`dir="auto"`) → show recent searches (local, clearable) when empty → debounce `250–300ms` → update URL `?q=&type=` → display grouped **All / Tracks / Artists / Albums / Playlists** tabs → tap Play directly on row or open detail page.
- **Empty / Error / Loading:** Thin inline shimmer while fetching; zero-result state shows query echo + spelling suggestion + "Explore Home" CTA; network error shows **Retry**.
- **A11y:** Clear button (`aria-label`), `role="tablist"` for category filters, `Esc` clears or closes overlay, announces result count politely.

```mermaid
flowchart LR
    S0["Open /search"] --> S1{"Query Empty?"}
    S1 -->|Yes| S2["Show Recent Searches + Quick Links"]
    S1 -->|No| S3["Debounce 250ms -> GET /search?q="]
    S3 -->|Loading| S4["Row/Card Skeletons"]
    S3 -->|0 Results| S5["Empty State + Retry/Explore CTA"]
    S3 -->|Error| S6["Inline Error + Retry"]
    S3 -->|Results| S7["Grouped Tabs: All / Tracks / Artists / Albums"]
    S7 -->|Tap Play| S8["Start Playback in Place"]
    S7 -->|Tap Title| S9["Navigate to Entity Page"]
```

---

## 5. Track Playback, Mini↔Full Transition, Controls & Recovery (Flows 7, 9, 10)

- **Flow 7 — Track Playback:**
  - **Happy Path:** User clicks Play → optimistic loading indicator on button/Mini Player → API resolves track & stream (`302` redirect or `206` Range) → audio plays → persists playback across all route transitions.
  - **Mini ↔ Full Player:** Tap/swipe up Mini Player → opens Full Player (2-col Artwork + Lyrics/Queue on desktop; vertical sheet on mobile); `Esc` / chevron / swipe down collapses back without audio stutter.
  - **Error Recovery:** Default Axios timeout `>= 15s` (`MUSE-08`); network drop/404 shows localized inline banner on Mini/Full Player with **Retry** & **Next**; consecutive-failure guard stops infinite skip loops after 5 failures.
  - **Pause/Resume Rule:** Resuming a paused track **never** resets `currentTime` to `0` (`audio-engine.ts` fix).
  - **Audio Focus:** Admin preview pauses main player so two `<audio>` instances never overlap.
- **Flow 9 — Previous & Next Track:**
  - **Previous:** If `currentTime > 3s` → restart current track to `0:00`. Else if queue has previous track (`index > 0`) → play previous track (**fixes `hasPrevious` bug at `0:00`**).
  - **Next:** Advance to next track in active order (or loop if `repeat=all`, or stop at end if `repeat=off`).
- **Flow 10 — Shuffle & Repeat:**
  - **Shuffle:** Toggle `off` ↔ `on` (preserves current playing track; reshuffles remaining queue deterministically so pressing Previous still steps cleanly).
  - **Repeat:** Cycle `off` → `all` → `one` → `off` with clear `aria-pressed` / `aria-label` state badge.

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Loading: Play Click
    Loading --> Playing: Stream Ready (200/206/302)
    Loading --> Error: Timeout / 404 / Decode Fail
    Playing --> Buffering: Network Stall
    Buffering --> Playing: Data Resumed
    Playing --> Paused: Pause Click / Audio Focus Lost
    Paused --> Playing: Resume (keep currentTime!)
    Error --> Loading: Retry Click
    Error --> Loading: Skip Next
    Playing --> Loading: Next / Prev / Track Ended
```

---

## 6. Queue Management (Flow 8)

- **Goal:** Control upcoming playback without interrupting the active track.
- **Entry:** Queue icon on Mini/Full Player.
- **Happy Path:** View **Now Playing** + **Next Up** list → Add to Queue (`⋯` menu on any track) appends with non-intrusive toast → Drag handle **or** keyboard Move Up/Down reorders → Remove button drops track immediately (no confirm dialog) → Tap item jumps straight to it.
- **Empty State:** "Queue is empty — add tracks from Home or Search."
- **Persistence:** Survives reload (restored paused).

---

## 7. Library Management & Playlists (Flows 11 & 12)

- **Flow 11 — Library Management (`/library?tab=liked|playlists|history`):**
  - **Like / Unlike:** Instant optimistic heart toggle + subtle toast with **Undo** on unlike (no confirm modal); guests tapping Like see friendly Sign-In prompt with `?redirect=`.
  - **Empty State:** Actionable card ("Save songs you love" → **Explore Home**).
- **Flow 12 — Playlist Creation & Editing (`/playlist/:id`):**
  - **Create:** Tap `+ New Playlist` → compact dialog (Title required, Description optional, Public toggle) → creates & navigates to playlist or updates list immediately.
  - **Add/Remove/Reorder Tracks:** `⋯` → **Add to Playlist** (multi-select or 1-tap); Remove shows toast + **Undo** (no modal); drag or keyboard reorder.
  - **Delete Playlist:** The **only** playlist action requiring a confirmation dialog ("Delete playlist? This cannot be undone." — explicit destructive verb).
  - **Error States:** Validation hint on empty title; inline error + rollback on failed optimistic mutation.

---

## 8. Artist & Album Exploration (Flows 13 & 14)

- **Artist (`/artist/:id`):** Artwork/name header → **Play Top Tracks** + **Follow/Unfollow** (optimistic toggle, auth-prompt for guests) → Top Tracks rows → Albums grid. Links cleanly to `/album/:id` and `/track/:id`.
- **Album (`/album/:id`):** Cover + title + clickable artist link + release year/count → **Play All** + **Shuffle** → ordered tracklist rows (`tabular-nums` track index). Missing ID renders branded 404.

---

## 9. Music Sharing (Flow 15)

- **Goal:** Share a track, album, artist, or public playlist link effortlessly.
- **Entry:** Share button / `⋯` menu on player bar, track row, or entity page.
- **Happy Path:** Uses native Web Share API on mobile when available; falls back to copying canonical URL (`https://<host>/track/:id`) + `success` toast ("Link copied").
- **Deep Link:** Opening shared link in a mobile browser loads playable guest preview (no forced login wall).

---

## 10. Consolidated List of Critical Interactions Requiring Implementation / Fixes

1. **Non-`403`-logout error handling** across all authenticated flows (`request-factory.ts`).
2. **Inline retry on `auth-guard` transient errors** (no redirect to `/auth`).
3. **Reactive OTP countdown timer** + `autocomplete="one-time-code"` (`stores/user-auth.ts`, `OTPStep`).
4. **Pause/Resume preserves `currentTime`** (`audio-engine.ts`).
5. **Previous button works at `0:00` when `index > 0`** (`stores/player.ts`).
6. **Axios timeout `>= 15s` + inline player Retry/Next recovery UI**.
7. **Single active audio focus** (admin preview pauses main player).
8. **Dynamic `dir` from `vue-i18n`** (remove hardcoded `dir="rtl"` on `PageHome.vue:3`).
9. **Debounced URL-synced `/search` with Persian normalization + zero-result recovery**.
10. **Optimistic Like/Remove with Undo toast** (reserve confirmation modals strictly for destructive deletes like Delete Playlist).
11. **Accessible keyboard controls** (`--focus-ring`, `Space` play/pause, `Esc` dismiss sheets/modals, `44×44px` mobile hit targets).
12. **Native Web Share + Clipboard fallback** on tracks, albums, artists, and public playlists.

---

## Unresolved Product Decisions
- Guest playback limits (if any) before prompting sign-in — **Default: unlimited guest streaming of public tracks during Closed Beta.**
- Branded Persian lyric-share image cards — **Targeted for P1 fast-follow after core MVP flows stabilize.**
