# MUSE — Phase 4 Implementation Progress (Final Ledger)

> **Last Updated:** 2026-12-25  
> **Overall Status:** All safe P0/P1 engineering fixes, design-system tokens, dead-code cleanups, SSRF/panic/error-leakage fixes, and test expansions are **COMPLETE and VERIFIED GREEN**.

## Completed Items

### Root (`mmk31585/music`)
- `M-07` `Dockerfile`: aligned Go builder image to `golang:1.27.4-alpine`.
- `MUSE-07` `vercel.json`: removed dead `/api/v1/cron/sync` cron entry.
- `MUSE-07b` `.github/workflows/go.yml`: updated stale Go `1.20` starter workflow to `submodules: recursive` + `backend/go.mod` + `-race`.
- `README.md`: rewritten to match actual umbrella+submodule layout & Go `1.27.4`.
- `AGENTS.md`: updated Go `1.27.4`, added `frontend/DESIGN.md`, linked Phase 1–4 docs & verified invariants.
- Full docs created under `docs/audit/`, `docs/product-strategy/`, `docs/design/`, `docs/implementation/`, and `docs/DECISIONS_AND_READINESS.md`.

### Backend (`mmk31585/music-backend`) — `go vet`, `go build`, `go test ./... -race` GREEN
- `MUSE-02`: Atomic Redis Lua script across `RateLimitIP`, `RateLimitOptional`, `RateLimitPhone` + `TestRateLimitIP_ConcurrentBurstAtomic`.
- `MUSE-01`: Collision-free `draft_<uuid>` PK + atomic `WHERE used_slots < max_slots` slot reservation + rollback on insert fail + 3 unit tests.
- `MUSE-05`: `?token=` JWT restricted strictly to `/stream` & `/cover` in `AuthMiddleware` + regression test.
- `MUSE-09`: `StreamAdminTrack` supports `STREAM_MODE=redirect`; `startPeriodicEnrichment` guarded by `RunBackgroundWorkers && os.Getenv("VERCEL") != "1"`.
- `MUSE-11` / `M-06`: Deleted dead `player.RegisterPrivateRoutes` (no `adminMW`) and dead `player/stream.go`.
- `SEC-09`: Added `importcmd.ValidateExternalURL` SSRF guard + 15-case unit test; wired into `Service.Download`.
- `SEC-10` / `L-01`: Fixed `backend/docker-compose.yml` worker build (`Dockerfile` + `CMD_DIR=worker`), bound dev ports to `127.0.0.1:`, fixed `redis-cli ping` healthcheck.
- `SEC-11`: Verified strict `switch` allowlist in `contribution/repository.go`.
- **Panic fix:** Replaced 3 unchecked `userIDValue.(string)` assertions in `permissions/middleware.go` with `c.GetString("auth_user_id")`.
- **Error-leakage fix:** Sanitized raw `err.Error()` 500 in `reactions/handler.go`.
- `M-02` / `M-03` / `L-02` / `M-07`: Removed duplicate RequestID & body-limit middlewares, replaced `time.Sleep` with `log.Sync()`, downgraded CORS preflight log to `Debug`, aligned `backend/Dockerfile` to `golang:1.27.4-alpine`.
- Offline tests: Migrated `realtime/{presence_test,ticket_test,ws_test}.go` to `miniredis` (14/14 PASS, zero live Redis noise).
- Newly tested modules (**+8**): `health`, `features`, `cacheadmin`, `follow`, `permissions`, `moderation`, `reputation`, `reactions`.

### Frontend (`mmk31585/music-frontend`) — `typecheck`, `vitest`, `vite build` GREEN
- `MUSE-03`: Selective HTTP `403` logout (`request-factory.ts`) + new `request-factory.test.ts` (2/2 PASS).
- `MUSE-08`: Default Axios timeout `1500ms` → `30000ms`; safe acyclic `manualChunks` (`1.7 MB` → `1.2 MB` main bundle, `342.92 kB` gzip, ~29% smaller).
- `MUSE-10`: `auth-guard.ts` shows error toast & redirects to Home on transient `getMyAccess()` error (no `/auth` bounce).
- `MUSE-13`: `hasPrevious` fixed at `0:00` (+2 unit tests); `play(src)` preserves `currentTime`; `fadeTo()` timer tracked & cleared.
- `FE-M03`: Reactive `otpSecondsRemaining`; removed dead `_otpIsUsernameStep`.
- `DES-01`: Applied Direction A ("Tehran After Dark": `#2DD4BF` / `#F59E0B` / `--focus-ring` / WCAG AA text alphas) in `main.css` & `PageHome.vue`; aligned PWA theme colors to `#07080b`; added `frontend/DESIGN.md`; updated `fonts.css` comments.
- `DES-06` / `DES-07`: Removed hardcoded `dir="rtl"` & `transition-all` in `PageHome.vue`, `HomeGreetingHero.vue` (5), `TrackCard.vue` (3); fallback title `'MUSE'`; localized `#route-announcer`; cleared focus timer.
- **Typecheck bug fixed:** `album_id` string normalization in `PageRecommendationsRecent.vue:42`.
- **Dead code deleted (15 files):** `PagePlaylists.vue`, `PageRecentlyPlayed.vue`, `PageBrowse.vue`, and 12 unused files in `src/pages/app/home/`.
- **Tooling:** Added `.github/workflows/ci.yml`; moved `@playwright/test` to `devDependencies`.

## Remaining (Human-Only & Dedicated Architectural PRs)
- Human-only: Rotate historical backend `.env` secrets (`MUSE-06`), confirm Vercel dashboard env vars (`STREAM_MODE=redirect`, `VITE_API_TIMEOUT_MS=30000`), commit/push working trees on clean branches.
- Dedicated follow-up PRs (see [NEXT_REFACTOR_PLAN.md](./NEXT_REFACTOR_PLAN.md)): `HttpOnly` refresh cookies (`MUSE-04`), `container.go` split, god-component splits, unified `LyricsView` & `Search`, DB schema consolidation (`listening_history` / `follow`).
