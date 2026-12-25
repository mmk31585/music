# MUSE — Phase 2.4: MVP Definition & Product Requirements Document (PRD)

> **Version:** 1.0 (Closed Beta MVP)  
> **Date:** 2026-12-25  
> **Status:** Draft — Awaiting Product Owner Approval (No Implementation Tasks Yet)  
> **Traceability:** Derived directly from `01-product-strategy.md`, `02-target-audience-and-personas.md`, `03-product-scope-and-prioritization.md`, and Phase 1 audits (`docs/audit/01`–`06`).

---

## 1. Product Overview

- **Vision:** A fast, culturally native, RTL-first Persian music streaming and poetry-forward discovery PWA.
- **Target Audience:** **S1 — Persian-First Everyday Listeners** (primary), with **S2 — Poetry & Lyrics Enthusiasts** as the organic sharing wedge.
- **Main Problem:** Global streaming platforms treat Persian as a secondary locale, while Telegram/file downloads lack unified libraries, queues, search, and synced lyrics.
- **Value Proposition:** Native Persian search normalization + calm RTL-first player + reliable queue/library + poetry-forward experience on imperfect mobile networks.
- **Release Objectives (Closed Beta):**
  1. Deliver a bug-free, trust-building core listening loop (Login → Discover/Search → Play → Save/Playlist → Return).
  2. Fix all P0 security, reliability, and playback blockers identified in Phase 1.
  3. Capture minimum privacy-safe analytics to validate Closed Beta hypotheses (`A1`–`A5`).
- **Non-Goals:** Global licensed catalog parity, live rooms/clubs/parties, expanded gamification/AI generators, payments/subscriptions/creator payouts, music videos, offline DRM playback, and native store releases.

---

## 2. Approved MVP User Journeys

1. **New user registration & onboarding:** Guest lands on `/` → taps Sign In → enters Iranian mobile → verifies 6-digit OTP → chooses username (invite code if gated) → optional 1-tap skippable genre onboarding → lands on `/`.
2. **Returning user login:** User enters Iranian mobile → verifies OTP → session restored cleanly to previous route or `/`.
3. **Finding music via search:** User opens `/search` (or overlay) → types Persian/English query (including Arabic letters/ZWNJ variants) → views grouped tracks/artists/albums → taps track to play or opens entity page.
4. **Discovering music from Home:** User opens `/` → browses Greeting Hero, Featured, New Releases, Personalized (auth), Recently Played, Popular → starts playback in 1 tap.
5. **Playing & controlling music:** User clicks play → audio streams (redirect/Range) → uses Play/Pause, Seek, Previous (respects `0:00` vs prior track), Next, Shuffle, Repeat, Volume → switches between Mini Player and Fullscreen Player.
6. **Managing the listening queue:** User adds track to queue, opens Queue panel, reorders or removes tracks, plays a track directly from queue.
7. **Saving music to Library:** Authenticated user likes/unlikes a track → views Liked Tracks & Recently Played inside `/library` (guests prompted gently to sign in).
8. **Creating & managing playlists:** User creates solo playlist, edits title/description, adds/removes/reorders tracks, deletes playlist with confirmation.
9. **Exploring tracks, albums & artists:** User navigates `/track/:id`, `/album/:id`, `/artist/:id` → views metadata/credits/artwork → plays track/album or follows artist.
10. **Sharing music:** User copies shareable link for a track, album, artist, or public playlist (opens cleanly as guest preview in mobile browser).

### 2.1 Core Journey Flow Diagrams

```mermaid
flowchart LR
    subgraph AUTH["Onboarding & Return Auth"]
        A1["Guest on /"] --> A2["/auth: Iranian Mobile"]
        A2 --> A3["POST /auth/otp/request"]
        A3 --> A4["Verify 6-digit OTP"]
        A4 -->|New User| A5["Username (+ Invite Code)"]
        A4 -->|Existing| A6["Authenticated Session"]
        A5 --> A7["Skippable Genre Picker"]
        A7 --> A6
    end
```

```mermaid
flowchart LR
    subgraph LISTEN["Core Listening Loop"]
        L1["Home / Search / Entity Page"] --> L2["Tap Play"]
        L2 --> L3["Stream (302 Redirect or 206 Range)"]
        L3 --> L4["Mini / Fullscreen Player"]
        L4 --> L5["Queue (Add / Reorder / Skip)"]
        L4 --> L6["Like / Add to Playlist"]
        L4 --> L7["Copy Share Link"]
        L6 --> L8["/library"]
    end
```

---

## 3. Functional Requirements (P0 Features)

### FR-01 — Phone+OTP Authentication & Session Stability
- **User Story:** As a Persian-speaking listener, I want to sign in with my mobile number and OTP and stay signed in reliably without random logouts.
- **Preconditions:** `AUTH_PHONE_OTP_ENABLED=true`; Redis/Postgres limiter reachable.
- **Main Flow:** Normalize Iranian mobile (`+989XXXXXXXXX`) → atomic rate-limit check (`MUSE-02`) → issue HMAC-hashed OTP → send via Kavenegar (or fake in dev) → verify OTP → issue rotating refresh + short-lived access token.
- **Alternative Flows:** Resend OTP after cooldown; new user completes username (+ `INVITE_CODE` if configured); logout revokes session + blocks JTI.
- **Error States:** `INVALID_PHONE`, `OTP_INVALID`, `OTP_EXPIRED`, `OTP_ATTEMPTS_EXCEEDED`, `RATE_LIMITED`, `SMS_TEMPORARILY_UNAVAILABLE`, `INVITE_REQUIRED`, `ACCOUNT_SUSPENDED`.
- **Business Rules:** Standard HTTP `403` permission denial **must NOT** destroy the user session (`MUSE-03`). Transient errors in `auth-guard` **must NOT** redirect to `/auth` (`MUSE-10`).
- **Permissions:** Public for OTP request/verify/resend/complete; authenticated for `/auth/me`, `/auth/logout`, `/sessions/*`.
- **Dependencies:** `MUSE-02`, `MUSE-03`, `MUSE-10`, Kavenegar SMS.
- **Acceptance Criteria:**
  - [ ] Invalid/non-Iranian numbers rejected with clear localized error.
  - [ ] 50 concurrent burst requests against rate-limited auth endpoint never exceed configured cap.
  - [ ] Receiving a non-session-revoked `403` keeps the user authenticated and shows an access-denied message.
  - [ ] OTP countdown timer ticks down visibly every second (`user-auth.ts` reactivity fix).

### FR-02 — Reliable Audio Playback & Controls
- **User Story:** As a listener, I want audio to start quickly, respond accurately to Play/Pause/Seek/Next/Previous, and recover gracefully from errors.
- **Preconditions:** Track is `published` + `is_public=true` (or owned/admin for preview).
- **Main Flow:** Client requests track metadata & stream → backend serves `302` presigned S3 URL (`redirect` mode) or `206 Partial Content` (`proxy` mode) → `AudioEngine` plays seamlessly.
- **Error States:** Network timeout, `404` missing media, unsupported codec, consecutive failure guard (pause + clear retry button).
- **Business Rules:** Default Axios timeout `>= 15000` ms (`MUSE-08`). `Previous` navigates to previous track when `currentTime == 0 && index > 0` (`MUSE-13`). Resuming a paused track never resets `currentTime` to `0`. `StreamAdminTrack` supports `STREAM_MODE=redirect` (`MUSE-09`).
- **Permissions:** Public/optional-auth for public tracks; `authMW + adminMW` for admin previews (`MUSE-11`).
- **Acceptance Criteria:**
  - [ ] Clicking Pause then Play resumes from paused timestamp.
  - [ ] Clicking Previous at `0:00` on track #2 plays track #1.
  - [ ] Seeking triggers proper byte-range (`206`) or presigned-URL seek without restarting playback.
  - [ ] Only one audio instance plays at a time (admin preview pauses main player).

### FR-03 — Listening Queue
- **User Story:** As a listener, I want to add, remove, reorder, and jump to tracks in my upcoming queue.
- **Main Flow:** Play track/album/playlist populates queue → add-to-queue appends → drag/reorder updates playback order → state persists across reloads for active session.
- **Acceptance Criteria:** Adding/reordering/removing preserves current playing track without stutter; shuffle/repeat behave deterministically.

### FR-04 — Home Discovery Feed
- **User Story:** As a new or returning listener, I want curated music ready to play immediately on opening MUSE.
- **Main Flow:** Render Greeting Hero, Featured (hidden if empty), New Releases, Personalized (auth only), Recently Played, Popular.
- **Business Rules:** `dir` must follow active locale (remove hardcoded `dir="rtl"` on `PageHome.vue:3`). Non-auth guests see public sections without 401 errors.
- **Acceptance Criteria:** Guest load shows playable music with 0 console errors; empty sections collapse cleanly without broken chrome.

### FR-05 — Unified Persian/English Search
- **User Story:** As a listener, I want to find tracks, artists, and albums even if I mix Arabic/Persian letters, omit ZWNJ, or search in English.
- **Main Flow:** User enters query (min 1–2 chars) → debounced API request → Persian-normalized backend search → grouped results with 1-tap play & navigation.
- **Error States:** Zero-result state with helpful suggestions; transient network error with retry CTA.
- **Acceptance Criteria:** Querying `ی/ي`, `ک/ك`, and ZWNJ variants returns consistent matches; no-result state offers clear recovery.

### FR-06 — Track, Artist & Album Pages
- **User Story:** As a listener, I want to inspect a track, album, or artist and start playback or explore related music.
- **Acceptance Criteria:** Valid routes (`/track/:id`, `/album/:id`, `/artist/:id`), localized document titles, working cover images (resolved via storage provider), 404 state for missing IDs.

### FR-07 — Library (Liked Tracks & History)
- **User Story:** As an authenticated listener, I want one place to revisit tracks I liked and recently played.
- **Error States:** Friendly empty state with "Explore Home/Search" CTA when empty.
- **Acceptance Criteria:** Like/unlike is idempotent; changes persist across reload; unauthenticated visits redirect smoothly to `/auth`.

### FR-08 — Solo Playlists (CRUD)
- **User Story:** As a listener, I want to create, edit, reorder, and delete my own playlists.
- **Permissions:** Only owner can edit/delete; public playlists readable by guests.
- **Acceptance Criteria:** Create/rename/add/remove/reorder/delete work without 500s under normal concurrency; confirmation dialog precedes delete.

### FR-09 — Invite-Gated Track Uploads (Closed Beta Supply)
- **User Story:** As an authorized beta uploader, I want to upload audio and cover art safely without collision errors.
- **Preconditions:** Authenticated user with `upload_track` permission; available upload slot.
- **Business Rules:** Draft primary key must be UUID/ULID; slot check + increment + draft insert execute inside one DB transaction (`SELECT ... FOR UPDATE`, fixing `MUSE-01`).
- **Acceptance Criteria:** Two concurrent draft-creation requests for the same user never collide on PK and never exceed `MaxSlots`.

### FR-10 — Core Admin Track & User Management
- **User Story:** As an admin, I want to review/manage tracks and users securely and preview private audio.
- **Permissions:** Strictly `authMW + adminMW` (delete dead `player.RegisterPrivateRoutes` — `MUSE-11`).
- **Acceptance Criteria:** Non-admin receives `403` on all `/admin/*` endpoints (and remains logged in); `StreamAdminTrack` supports `redirect` mode.

---

## 4. Non-Functional Requirements

| Category | Requirement | Proposed Target *(Needs Technical Validation)* |
|---|---|---|
| **Performance** | Initial web/PWA JS payload split; cold-start safe timeouts | Main JS chunk reduced from `1.7 MB` to `< 500 KB` gzipped target; Axios default timeout `15–30s` |
| **Security** | Atomic rate limiting, no `?token=` leakage on non-stream routes, no XSS, secret hygiene | Pass `gitleaks`, `trivy`, and race tests on rate limiter & upload tx |
| **Reliability** | Graceful degradation if Redis/ML/enrichment services are down | Core catalog, auth status, and playback remain usable; zero `403` session wipes |
| **Accessibility** | Keyboard focus visibility, screen-reader announcements, reduced motion | Zero critical `@axe-core/playwright` violations on Home, Search, Auth, Library, Player |
| **Responsiveness** | Usable mobile, tablet, and desktop layouts (`320px`–`1440px`) | Zero horizontal overflow; bottom mini-player never blocks primary CTAs |
| **Localization** | True bilingual `fa` (RTL) / `en` (LTR) support | `dir`, page titles, route announcements, and error toasts driven by `vue-i18n` |
| **Observability** | Structured logs (no PII/tokens), error tracking, health checks | Sentry/Zap/Prometheus active; no tokens or phones logged unmasked |
| **Scalability** | Serverless-safe DB pooling & redirect-based audio delivery | `pgxpool` capped appropriately on serverless; audio bytes offloaded to S3 |
| **Data Consistency** | Atomic transactions for uploads, slots, session rotation, playlists | Zero PK collisions or slot bypasses under `-race` concurrency tests |

---

## 5. Minimum Product Analytics (Privacy-Safe)

> Do **not** log raw phone numbers, tokens, IP addresses, or private messages in analytics event metadata. Use anonymous/hashed session IDs where possible.

| Event Name | Trigger | Required Properties | Purpose / KPI |
|---|---|---|---|
| `auth_otp_requested` | User submits phone | `is_new_flow`, `client_type` | OTP funnel start |
| `auth_otp_verified` | OTP accepted | `is_new_user`, `duration_ms` | Registration / login conversion |
| `onboarding_completed` / `onboarding_skipped` | Onboarding exit | `genre_count` | Onboarding friction vs completion |
| `home_section_clicked` | User clicks item on Home | `section`, `position`, `entity_type` | Discovery effectiveness |
| `search_performed` | Search executed | `query_length`, `result_count`, `has_persian` | Zero-result rate & search success |
| `search_result_clicked` | User clicks result | `entity_type`, `position` | Search relevance |
| `playback_started` | Audio begins playing | `track_id`, `source`, `stream_mode` | First-play conversion & starts |
| `playback_qualified` | Played ≥30s or ≥50% | `track_id`, `listened_ms` | Engagement & retention |
| `playback_error` | Audio error/timeout | `error_code`, `stream_mode`, `source` | Playback reliability |
| `track_liked` / `track_unliked` | Like toggled | `track_id` | Library adoption |
| `playlist_created` / `playlist_track_added` | Playlist mutated | `playlist_id`, `track_count` | Playlist adoption |
| `share_link_copied` | User copies share URL | `entity_type` | Organic sharing intent |

---

## 6. Success Metrics (KPIs — *No Invented Baselines*)

| KPI | Definition | Calculation | Source | Target-Setting Method |
|---|---|---|---|---|
| **Activation Rate** | New users who play ≥1 qualified track in first session | `activated_users / new_verified_users` | Analytics events | Set baseline during Week 1–2 of Closed Beta |
| **First-Play Conversion** | Visitors who start playback during session | `sessions_with_playback_started / total_sessions` | Analytics | Baseline in Beta, improve iteratively |
| **Search Success Rate** | Searches followed by a result click or play | `searches_with_click / total_searches` | Analytics | Monitor zero-result % downward |
| **Playback Reliability** | Playback attempts without error/timeout | `1 - (playback_error / playback_started)` | Analytics + Sentry | Aim for near-zero fatal errors post-fix |
| **D1 / D7 Retention** | Verified users returning 1 / 7 days after signup | `returning_users_dN / cohort_size` | Backend history/events | Establish cohort baseline in Closed Beta |
| **Listening Engagement** | Median qualified plays & minutes per active user/day | Median across active cohort | Analytics | Compare weekly cohort trend |
| **Playlist Adoption** | Active users creating ≥1 playlist | `users_with_playlist / active_users` | DB / Analytics | Baseline in Beta |

---

## 7. Release Acceptance Criteria (Prioritized P0 Checklist)

- **Product:** All 9 P0 MVP features end-to-end usable; secondary beta features clearly separated or flagged.
- **UX / A11y:** No `403` false logout; `Previous` & `Pause/Resume` work accurately; keyboard focus visible on core flows; no hardcoded `dir="rtl"` when `en` active; clear empty states on Library/Playlists/Search.
- **Backend:** `MUSE-01` (upload tx/PK), `MUSE-02` (atomic rate limiter), `MUSE-05` (`?token=` restricted), `MUSE-09` (enrichment goroutine + admin redirect), `MUSE-11` (`RegisterPrivateRoutes` deleted) merged with `go test ./... -race` green.
- **Frontend:** `MUSE-03` (`403` fix), `MUSE-08` (timeout `>=15s` + bundle split), `MUSE-10` (cached permissions + error UI), `MUSE-13` (player fixes) merged with `typecheck`, `test:unit:run`, `build-only` green.
- **Security:** Historical secret rotation complete (`MUSE-06`); tracked `frontend/.env.*` audited; `gitleaks` & `trivy` clean.
- **QA:** Core Playwright E2E suite (Guest Home → OTP → Search → Play/Controls → Queue → Playlist → Logout) + `@axe-core/playwright` baseline passing.
- **Ops:** Working backend & frontend CI; reconciled `frontend/` submodule pointer; Vercel repo/root topology verified; Neon backup/restore procedure documented.

---

## 8. Open Questions Requiring Product Owner Approval

1. **Content Licensing & Ownership Policy:** What exact ownership verification applies to invite-gated uploads before public launch?
2. **Geographic Availability:** Should Closed Beta / Public Web restrict access or OTP solely to Iranian `+98` numbers, or allow diaspora users later?
3. **Free vs. Premium Entitlements:** Will MUSE remain 100% free during Closed Beta, and what future entitlement model (if any) is planned?
4. **Offline Playback Rights:** Is offline caching allowed for user-uploaded tracks in future mobile/PWA releases?
5. **Native Mobile Timing:** Should the 2 local Capacitor Android commits (`aeb46ec`, `397751a`) be pushed to a feature branch and deferred until after Public Web Launch?
6. **Monetization Direction:** Confirm that payments (IDPay/Zarinpal) remain completely out of scope for Closed Beta.
7. **Deployment Topology:** Confirm the authoritative Vercel setup for `music-three-coral.vercel.app` and whether `/api/v1/cron/sync` should be deleted or built.

---

## Executive Summary & Approval Request

This PRD locks MUSE's Closed Beta MVP around **9 P0 core listening features** serving **Persian-First Everyday Listeners (S1)** with **Poetry & Lyrics (S2)** as the top P1 differentiator. All requirements are directly traceable to Phase 1 verified findings and Phase 2 strategy docs, with zero invented baselines or business decisions.

**Decisions needed from Product Owner before creating Phase 3 implementation tasks:** Confirm answers to the **7 Open Questions in Section 8** and approve the P0 MVP boundary & Closed Beta acceptance checklist in Section 7.
