# MUSE — Phase 1.6: Final Product & Technical Audit Report & 90-Day Roadmap

> **Date:** 2026-12-25  
> **Consolidated From:** `01-project-discovery.md` through `05-security-performance-quality.md` (all verified directly against the current workspace on 2026-12-25).  
> **Purpose:** Authoritative Phase 1 baseline and foundation for Phase 2 execution. **No source code, configs, or dependencies were modified.**  
> **Honesty & Evidence Policy:** Facts are cited to exact file paths and line numbers. Live runtime metrics (Lighthouse, Neon `EXPLAIN ANALYZE`, live API latency, visual screenshots, user research) were **not** executed in this offline sandbox and are explicitly labeled as **Unverified / Requires Live Check**.

---

## 1. Current Product Assessment

**What MUSE is today:**  
MUSE is a **Persian-first, RTL-first music streaming platform** organized as a parent umbrella repository (`mmk31585/music`) wrapping two Git submodules — `backend/` (`mmk31585/music-backend`, Go `1.27.4` / Gin / PostgreSQL 17 / Redis / S3 / Kavenegar OTP) and `frontend/` (`mmk31585/music-frontend`, Vue `3.5` / Vite `7` / Pinia `3` / PrimeVue `4` / Tailwind `v4` / Capacitor `9` Android) — plus an inline Python FastAPI/Celery ML service (`moja-ml-service/`).

- **What works (code-verified):** Solid Go modular-monolith architecture (38 domain modules, 82 migrations), hardened JWT + `sid` revocation + JTI blocklist + per-request DB role/status checks, Phone+OTP flow behind Kavenegar SMS + circuit breaker, lazy HTTP Range/`206` streaming (`streaming.Serve`), zero XSS sinks in Vue, strong `SecurityHeaders()`, HMAC-verified ML callbacks, calm `PageHome.vue` discovery structure, Tailwind v4 semantic design tokens with Vazirmatn font, Workbox PWA caching excluding private APIs/streams, and clean 5s polling fallback on `*.vercel.app` when WebSockets are unsupported.
- **What is incomplete / duplicated:** Play-history (2 tables), follows (3 tables), WebSockets (2 routes), home-section directories (`components/music/home/` vs `pages/app/home/`), search UIs (`PageSearch.vue` + `SearchOverlay.vue`), 3 orphaned pages (`PagePlaylists`, `PageRecentlyPlayed`, `PageBrowse`), 3 competing `docker-compose.yml` files, missing creator artist↔user ownership link, unverified `/api/v1/cron/sync`, Swagger missing ~130 routes, and 13 zero-test backend modules / only 2 frontend component tests.
- **What is broken (verified bugs):**
  - `upload.Service.CreateDraft` (`upload/service.go:37-76`): deterministic colliding PK & non-transactional slot race.
  - `RateLimitIP` / `RateLimitOptional` (`common/middleware/ratelimit.go:22-116`): non-atomic Redis TOCTOU race & fail-open when Redis is `nil`.
  - `request-factory.ts:116-129`: **any HTTP `403`** destroys the user session and redirects to login.
  - `auth-guard.ts:47-61`: transient permission API errors redirect to login.
  - `player.ts:192-195` & `audio-engine.ts:190-198`: `hasPrevious` disabled at `0:00` when shuffle is off; `play(src)` restarts paused track from `0:00`.
  - Root `.github/workflows/{ci,deploy,go}.yml`, root `vercel.json`, and `backend/docker-compose.yml` reference wrong paths or missing `Dockerfile.worker`.
- **Cross-report reconciliation note:** Older `backend/docs/audit/00-summary.md` items regarding missing JTI blocklist, missing Range/`206`, wildcard CORS on player handlers, and missing `MaxMultipartMemory` are **stale / already fixed** and excluded from the active issue register below.

---

## 2. Feature Status Matrix

| Capability | Status | Evidence / Key Note |
|---|---|---|
| **Authentication (Phone+OTP, JWT, Sessions)** | Implemented but needs improvement | Solid core (`auth/middleware.go`, `auth/service.go`), but `403` forces logout, dual token storage (`localStorage` + JS cookies), `?token=` too broad, dead passwordless `Login`/`Register`. |
| **Onboarding** | Partially implemented | `PageGenreOnboarding.vue` (2,139L) exists; live cold-start UX **not verified**. |
| **Home** | Implemented but needs improvement | `PageHome.vue` has clean 6-section flow; hardcodes `dir="rtl"`, uses `transition-all`, duplicate unused `pages/app/home/` directory. |
| **Search** | Implemented but needs improvement | Persian normalization & ranking tests exist in `backend/internal/modules/search/`; frontend split across huge `PageSearch.vue` (1,733L) & `SearchOverlay.vue` (1,598L). |
| **Player (Mini / Full / Controls)** | Broken (minor bugs) | `streaming.Serve` supports Range/`206` & `redirect`; frontend has `hasPrevious` bug at `0:00`, `play(src)` restart bug, `fadeTo` timer leak, 28 overlapping player files. |
| **Queue** | Implemented and verified (unit tests) | `queue-manager.test.ts` & `playback-queue.spec.ts` exist; live drag/reorder edge cases need browser verification. |
| **Library** | Implemented but needs improvement | `PageLibrary.vue` (2,335L) consolidates `/playlists` & `/recently-played` redirects; `PagePlaylists` / `PageRecentlyPlayed` orphaned. |
| **Playlists** | Implemented but needs improvement | CRUD & collaborators migrations (`000082`) exist; `PagePlaylistDetail.vue` is 1,463L; verify concurrent position collisions from prior audit. |
| **Tracks / Artists / Albums** | Implemented but needs improvement | Full backend modules & frontend pages (`PageTrack`, `PageArtist`, `PageAlbum`); English route titles; live visual QA needed. |
| **Lyrics** | Partially implemented | Backend `lyrics` + ML webhook module exist; frontend has 3 overlapping lyrics components; live sync quality **not verified**. |
| **Recommendations** | Partially implemented | Worker fixed SQL bug (`STATE.md`); cold-start & personalization quality **not verified** live. |
| **User Profiles & Settings** | Implemented but needs improvement | `PageUserProfile.vue` (2,191L) + lifecycle/deletion endpoints; needs decomposition & live QA. |
| **Social (Clubs / Live Rooms / Parties)** | Partially implemented | Modules & pages exist; live WS degrades to 5s polling on `*.vercel.app`; `follow` duplicated across 3 tables. |
| **Notifications** | Implemented and verified (backend) | In-process event handler delivers notifications (`STATE.md`); frontend real-time relies on WS/polling. |
| **Uploads** | **Broken (race/PK bug)** | `upload.Service.CreateDraft` (`upload/service.go:37-76`) has deterministic colliding PK + non-transactional slot race. |
| **Admin Capabilities** | Implemented but needs improvement | Extensive admin pages; `StreamAdminTrack` skips `STREAM_MODE=redirect`; `TrackFormDialog.vue` is 2,483L; `cacheadmin` & `moderation` lack tests; dead `RegisterPrivateRoutes` lacks `adminMW`. |

---

## 3. Unified Issue Register (Deduplicated)

| ID | Domain | Severity | Description & Evidence | User / Tech Impact | Deps | Recommended Solution |
|---|---|---|---|---|---|---|
| **MUSE-01** | Backend / DB | **Critical** | Non-transactional `upload.CreateDraft` with deterministic PK `draft_<user>_<used+1>` (`upload/service.go:37-76`). | 500 errors / PK collisions / slot bypass under concurrent uploads. | None | UUID/ULID PK + single DB tx (`SELECT ... FOR UPDATE`). |
| **MUSE-02** | Security / Backend | **Critical** | Non-atomic `GET`/`SET`/`INCR` rate limiter TOCTOU race & fail-open when Redis is `nil` (`ratelimit.go:22-116`). | Auth/OTP abuse & brute-force risk under concurrency or Redis outage. | Redis | Atomic Lua script (`INCR`+`EXPIRE`); fail-closed/fallback on auth/OTP. |
| **MUSE-03** | Frontend / UX | **Critical** | Any HTTP `403` wipes auth state & redirects to login (`request-factory.ts:116-129`). | Users unexpectedly logged out with false "Session expired" toast. | Backend error codes | Distinguish real session-revoked errors from standard `403` denials. |
| **MUSE-04** | Security | **High** | Dual token persistence (`localStorage` + non-`HttpOnly` `secure: true` cookies) (`user-auth.ts:152-176`). | Doubled XSS theft surface; silent cookie failure on plain HTTP dev. | Backend cookie config | `HttpOnly` refresh cookie + in-memory access token (single store for mobile). |
| **MUSE-05** | Security | **High** | `?token=` JWT accepted on every `AuthMiddleware` route (`auth/middleware.go:55-61`). | Token leakage in server/proxy logs, history, `Referer`. | Media ticket flow | Restrict `?token=` to streaming routes only & scrub logs. |
| **MUSE-06** | Security / Infra | **High** | Historical `.env` secrets rotation pending (`STATE.md`) + tracked `frontend/.env.android` & `.env.vercel`. | Potential credential exposure in Git history or future commits. | Human-only | Rotate historical secrets; audit & untrack non-example `.env.*` files. |
| **MUSE-07** | Infrastructure | **High** | Broken root `.github/workflows/{ci,deploy,go}.yml`, broken root `vercel.json` (wrong path + missing `/api/v1/cron/sync`), no frontend CI, drifted `frontend/` submodule (`+397751a`). | Broken CI/CD & ambiguous production deploy source of truth. | Human confirmation | Fix/remove root workflows & cron; add `frontend/.github/workflows/ci.yml`; reconcile submodule. |
| **MUSE-08** | Performance | **High** | `1.7 MB` main JS bundle (`dist/assets/index-yLxO8Idr.js`) & `1500` ms default Axios timeout (`client.ts:4`). | Slow mobile load & premature cold-start timeouts. | None | Acyclic `manualChunks` + lazy loading; raise default timeout to `15000–30000` ms. |
| **MUSE-09** | Backend / Rel | **High** | `startPeriodicEnrichment` ignores `VERCEL=1`/`RUN_BACKGROUND_WORKERS=false` (`routes.go:223-229`); `StreamAdminTrack` skips `STREAM_MODE=redirect` (`player/handler.go:167-214`). | Duplicate background runs / serverless admin stream timeouts. | None | Move enrichment to `WorkerContainer`; add `redirect` branch to `StreamAdminTrack`. |
| **MUSE-10** | Frontend / UX | **High** | `auth-guard.ts:47-61` uncached `getMyAccess()` + login redirect on API errors. | Extra latency per nav; transient errors look like logouts. | None | Cache permissions in Pinia; render inline retry error on failure. |
| **MUSE-11** | Security / Backend | **High** | Dead exported `player.RegisterPrivateRoutes` mounts `/admin/player/*` without `adminMW` (`player/routes.go:16-23`). | Latent privilege-escalation footgun. | None | Delete `RegisterPrivateRoutes`. |
| **MUSE-12** | Product / DB | **High** | Duplicated play history (2 tables), follows (3 tables), WS routes (2), home dirs (2), search UIs (2), and 3 orphaned pages. | Split truth, visual drift, high maintenance cost. | Product decision | Pick canonical module/table/component per domain; deprecate duplicates. |
| **MUSE-13** | Frontend / UX | **Medium** | Player bugs (`hasPrevious` at `0:00`, `play(src)` restart, `fadeTo` timer leak, duplicate `newUuid`, swallowed errors, multi-audio focus). | Noticeable playback friction & lost tracking errors. | None | Fix in `player.ts` & `audio-engine.ts`; unify lyrics components. |
| **MUSE-14** | Frontend / UX | **Medium** | God-components (`TrackFormDialog` 2,483L, `PageLibrary` 2,335L, `PageUserProfile` 2,191L, `PageGenreOnboarding` 2,139L, `FullscreenPlayer` 2,032L). | Slow dev velocity, brittle UI changes. | None | Incremental decomposition into sub-components & composables. |
| **MUSE-15** | UX / A11y | **Medium** | Hardcoded `dir="rtl"` (`PageHome.vue:3`), mixed Persian/English strings, English route titles/announcer, `186` `outline-none` usages, `65` `transition-all` usages, sparse `EmptyState` (`17`). | Broken LTR mode, keyboard focus gaps, motion jank. | None | Full `vue-i18n` pass, `:focus-visible` audit, explicit transitions, empty states. |
| **MUSE-16** | Testing | **Medium** | 13 zero-test backend modules; only 2 frontend component tests; no frontend CI. | High regression risk across admin, auth, moderation, UI. | MUSE-07 | Add tests for highest-risk modules & core UI flows + axe-core E2E. |
| **MUSE-17** | Infrastructure | **Medium** | Go version mismatch (`1.27.4` vs `1.25.9` vs `1.20`), dead passwordless `auth.Service.Login`, duplicate middlewares (`cmd/api/main.go`), `backend/docker-compose.yml` missing `Dockerfile.worker`, `capacitor.config.ts` `cleartext: true`. | Build drift, latent auth footgun, Android HTTP exposure. | None | Align versions, remove dead code/dups, disable cleartext in prod builds. |
| **MUSE-18** | Security / Perf | **Medium** | Potential SSRF via `yt-dlp` (`importcmd`), `RangeReadSeeker` small-chunk reads in proxy mode, CORS header reflection, `171` TS `any`, `@playwright/test` in `dependencies`. | Needs targeted verification & hygiene tightening. | None | Add URL/IP guard, benchmark proxy reads, allowlist CORS headers, move Playwright to `devDependencies`. |

---

## 4. Launch Readiness Evaluation

| Target Milestone | Ready? | Blockers & Prerequisites |
|---|---|---|
| **Internal Testing** | **Conditional YES** | Fix `MUSE-01` (upload race), `MUSE-03` (`403` logout bug), and `MUSE-08` (`1500` ms timeout) first. |
| **Closed Beta (Invite-only)** | **Conditional GO (after P0s)** | All **P0** items (`MUSE-01`–`MUSE-09` core subset) + confirm Vercel deployment topology + historical secret rotation complete. |
| **Public Web Launch** | **NO-GO (for now)** | Requires P0 + P1 completion: bundle split, full CI/CD, consolidated auth cookies, SSRF check on `yt-dlp`, Neon backup/restore drill, live Lighthouse & Playwright E2E + axe-core gate. |
| **Native Android/iOS Release** | **NO-GO (for now)** | Unpushed Android commits, `cleartext: true` / `allowMixedContent: true` must be disabled for release, real-device background playback & store assets/signing pending. |
| **Desktop Release** | **NO-GO (out of scope)** | No desktop packaging (Electron/Tauri) exists; rely on PWA first. |

---

## 5. Prioritized Product Backlog

- **P0 — Launch Blockers (Must fix before Closed Beta / Public):** `MUSE-01` (upload tx/PK), `MUSE-02` (atomic rate limiter), `MUSE-03` (`403` no longer logs out), `MUSE-06` (secret rotation + `.env.*` audit), `MUSE-07` (fix broken CI/Vercel/cron + submodule sync), `MUSE-08` (`1500` ms timeout + initial bundle split), `MUSE-09` (enrichment goroutine + `StreamAdminTrack` redirect), `MUSE-11` (delete `RegisterPrivateRoutes`).
- **P1 — Important Improvements (High UX/stability value):** `MUSE-04` (`HttpOnly` refresh cookie), `MUSE-05` (restrict `?token=`), `MUSE-10` (cache `getMyAccess`), `MUSE-13` (player bugs + lyrics unification), `MUSE-15` (i18n/RTL, `:focus-visible`, `transition-all`, empty states), `MUSE-16` (critical backend/frontend tests), `MUSE-17` (Go version alignment, dead `Login`, duplicate middlewares, `Dockerfile.worker`, Android `cleartext`).
- **P2 — Future Opportunities (Post-launch):** `MUSE-12` (full schema consolidation for play-history/follows/WS), `MUSE-14` (full god-component decomposition), Persian-first brand visual refresh (turquoise/lapis/amber vs Spotify green), poetic lyric-share story cards, live rooms/parties/clubs on dedicated WS host, creator ownership linking.

---

## 6. Recommended 90-Day Roadmap

| Phase | Timeline | Focus & Key Tasks | Role | Est. Effort | Acceptance Criteria |
|---|---|---|---|---|---|
| **Phase A: Stabilize & Secure** | Days 1–21 | Fix `MUSE-01`–`MUSE-03`, `MUSE-05`, `MUSE-09`, `MUSE-11`; raise Axios timeout; complete `MUSE-06` secret rotation (human); remove dead `auth.Service.Login` & dup middlewares. | Backend + Frontend + Human | ~2–3 weeks | `go test -race` passes incl. concurrent upload & rate-limit tests; `403` keeps session alive; secrets rotated. |
| **Phase B: CI/CD, Performance & Core UX** | Days 22–50 | Fix root/backend/frontend CI (`MUSE-07`), reconcile `frontend/` submodule, align Go `1.27.4` & `Dockerfile.worker`, split `1.7 MB` bundle, fix `MUSE-10`/`MUSE-13` player bugs, disable Android `cleartext`. | DevOps + Frontend | ~3–4 weeks | Green CI on both submodules; main JS chunk reduced >40%; previous/pause/resume bugs fixed. |
| **Phase C: Quality, A11y & Closed Beta Polish** | Days 51–75 | Tests for `permissions`/`moderation`/`follow`/player components + Playwright E2E + axe-core (`MUSE-16`), i18n/RTL & `:focus-visible` sweep (`MUSE-15`), `MUSE-04` cookie migration, Neon backup/restore drill & Lighthouse audit. | QA + Frontend + Backend | ~3–4 weeks | Core E2E suite green in CI; zero critical axe violations; documented rollback & restore drill verified. |
| **Phase D: Consolidation & Differentiation** | Days 76–90 | Deprecate orphaned pages & dup home/search dirs, unify Lyrics UI, plan `follow`/history migration, ship 1 signature Persian feature (e.g., lyric-share card). | Product + Design + Fullstack | ~2–3 weeks | Single canonical route/component per core feature; Closed Beta feedback triaged for Public Launch. |

---

## 7. Antigravity Execution Plan (Phase 2 Orchestration)

- **Parallel Agent Tracks (disjoint files — zero merge conflicts):**
  - **Agent 1 (`music-backend` — Security/Reliability):** `upload/service.go`, `ratelimit.go`, `player/routes.go`, `player/handler.go`, `auth/middleware.go`, `cmd/api/main.go`.
  - **Agent 2 (`music-frontend` — Auth/Perf/Player):** `request-factory.ts`, `client.ts`, `auth-guard.ts`, `stores/player.ts`, `audio-engine.ts`, `vite.config.ts`.
  - **Agent 3 (`DevOps / Root Repo`):** `.github/workflows/`, `vercel.json`, `backend/docker-compose.yml`, `README.md`.
- **Sequential Dependencies:**
  - `MUSE-04` (`HttpOnly` cookie migration) requires Backend cookie contract **before** Frontend `user-auth.ts` switch.
  - Submodule pointer bump in `music` happens **after** `music-backend` and `music-frontend` PRs merge.
- **Human-Only Approvals Required:**
  - Rotating historical `.env` secrets and checking Vercel project/dashboard settings.
  - Deciding whether to push or discard the 2 local Android commits (`aeb46ec`, `397751a`).
  - Confirming `/api/v1/cron/sync` intent and `moja-ml-service` production hosting.
  - Any schema migration against production Neon.
- **Verification Gate for Every Task:** Run `go test ./... -race` + `go vet ./...` for backend; `npm run typecheck`, `npm run test:unit:run`, `npm run build-only` for frontend; keep commits small & scoped to one issue ID.

---

## 8. Final Decision Summary

1. **Current Maturity Assessment:** **Late Alpha / Early Closed-Beta candidate** — rich architecture and impressive breadth, held back by a few sharp correctness/security bugs, CI/repo drift, and scope sprawl.
2. **Top 10 Launch Blockers:** `MUSE-01` (upload PK/tx), `MUSE-02` (rate-limit TOCTOU), `MUSE-03` (`403` logout), `MUSE-06` (secret rotation + tracked `.env.*`), `MUSE-07` (broken CI/Vercel/submodule drift), `MUSE-08` (`1.7 MB` bundle + `1500` ms timeout), `MUSE-09` (enrichment goroutine + admin stream redirect), `MUSE-10` (`auth-guard` error logout), `MUSE-11` (`RegisterPrivateRoutes` no `adminMW`), `MUSE-05` (`?token=` leakage).
3. **Top 10 Highest-Value Improvements:** `HttpOnly` refresh cookies, player `hasPrevious`/`play(src)` fixes, unified Lyrics mode, `vue-i18n`/RTL completion, `:focus-visible` audit, god-component decomposition, empty states, Go version alignment, critical test coverage, and Persian-first brand differentiation.
4. **Recommended MVP Scope (Closed Beta):** Phone+OTP Auth, Home, Unified Search (Persian + English), Track/Artist/Album pages, reliable Player + Queue + Lyrics, Library + Playlists, Invite-gated Uploads (once `MUSE-01` is fixed), and core Admin track/user management.
5. **Features to Postpone:** Live Rooms/Listening Parties/Clubs (until dedicated WS host exists), Gamification expansion, AI Playlist/Mood expansion, Creator revenue dashboards (until artist↔user ownership link exists), native iOS/Android store release.
6. **Recommended Launch Strategy:** Invite-only **Closed Beta (web/PWA first)** with small Persian music cohort after Phase A completes → measure real Neon/API/Lighthouse metrics → harden in Phases B–C → open Public Web Launch before tackling native mobile stores.
7. **Closed Beta Go / No-Go Recommendation:** **NO-GO *today* → Conditional GO once P0 fixes (`MUSE-01`, `MUSE-02`, `MUSE-03`, `MUSE-06`, `MUSE-07` Vercel/submodule clarity, `MUSE-08` timeout, `MUSE-09`, `MUSE-11`) are verified.** Estimated path to safe Closed Beta: **~2–3 focused weeks**.

---

*Awaiting human approval of this roadmap and confirmation of Section 7 questions in `01-project-discovery.md` before beginning any Phase 2 implementation.*
