# MUSE — Phase 1.2: Backend Technical Audit

> **Date:** 2026-12-25  
> **Target:** `backend/` (`github.com/mmk31585/music-backend`, `main` @ `6023e32`) + relevant root deployment configs (`vercel.json`, `docker-compose.yml`, `.github/workflows/`).  
> **Scope:** Read-only audit. No source code, migrations, configs, or database data were modified. No secrets are exposed.  
> **Verification Note:** Findings below are verified against the **current** codebase, not copied blindly from the older `backend/docs/audit/00-summary.md` (several older items — e.g., JWT JTI blocklist, `sid` session revocation, per-request DB role/status lookup, HTTP Range/206 serving via `streaming.Serve`, removal of wildcard CORS on player handlers, and `MaxMultipartMemory` — have since been fixed).

---

## 1. Architecture Overview

The backend follows a modular monolith layout in Go (`go 1.27.4` in `backend/go.mod`):

- **Entrypoints (`backend/cmd/`):**
  - `cmd/api/main.go`: Gin HTTP server, OTel tracing, Sentry, middleware stack, graceful shutdown, optional in-process worker startup.
  - `cmd/worker/main.go`: Standalone background worker binary (`analytics`, `analytics_retention`, `cleanup`, `recommendation`, `importcmd/worker`).
  - `cmd/migrate/main.go`: Embedded Goose migration runner.
- **Composition Root (`backend/internal/app/`):**
  - `bootstrap.go` (81 lines): Config, Zap logger, optional auto-migrate, `pgxpool`, Redis (soft-fail if unavailable), validator, event bus.
  - `container.go` (**1,043 lines**): Manual constructor DI wiring ~38 domain modules + event subscriptions.
  - `routes.go` (261 lines): Single route registration point under `/api/v1`, plus Swagger, Prometheus `/metrics`, legacy `/ws`, and `startPeriodicEnrichment` goroutine.
  - `worker_container.go` (197 lines): Wires the 5 background workers.
- **Domain Modules (`backend/internal/modules/`):** 38 modules generally following `model.go / repository.go / service.go / handler.go / dto.go / routes.go`.
- **Platform Layer (`backend/internal/platform/`):** 17 packages (`audio`, `cache`, `circuitbreaker`, `database`, `events`, `fuzzy`, `logger`, `metrics`, `opensearch`, `payment`, `sentry`, `sms`, `storage`, `streaming`, `tracing`, `web`, `ws`).
- **Database:** PostgreSQL 17 via `pgx/v5` pool (`MaxConns=10`, or `4` when `VERCEL=1`), plus `sqlx` wrapper for some repositories; 82 Goose SQL migrations up to `000083_add_cover_key_columns.sql`.

---

## 2. Audit Findings by Severity

### Critical Findings

#### C-01. Non-transactional draft creation with deterministic colliding primary key & slot bypass race
- **Finding:** `upload.Service.CreateDraft` builds the draft ID using `fmt.Sprintf("draft_%s_%d", userID, slots.UsedSlots+1)` and performs `GetUploadSlots` → `CreateDraft` → `IncrementSlots` as three separate non-transactional calls.
- **Evidence:** `backend/internal/modules/upload/service.go:37-76`.
- **Why it matters:** Under concurrent uploads from the same user, two requests read the same `UsedSlots`, generate the same primary key (causing 500/UNIQUE violation), or bypass `MaxSlots`. If slots are ever decremented after a draft is deleted, future uploads collide with surviving draft IDs.
- **Verification:** Send two simultaneous `POST` requests to create upload drafts for the same user (or run a race test against Postgres).
- **Recommended solution:** Use a UUID/ULID primary key for drafts, and wrap slot check + increment + draft insert inside a single transaction (`SELECT ... FOR UPDATE` on the user's slot row).
- **Priority:** P0 (Immediate).

#### C-02. Rate-limiting middleware has a TOCTOU race condition and fails open when Redis is unavailable
- **Finding:** `RateLimitIP` and `RateLimitOptional` execute `GET` → compare `count >= requests` → `SET` or `INCR` as separate non-atomic Redis calls, and silently bypass rate limiting (`c.Next()`) when `rdb == nil` or on Redis errors.
- **Evidence:** `backend/internal/common/middleware/ratelimit.go:22-116`.
- **Why it matters:** Concurrent burst requests (e.g., against `/auth/refresh` or `/auth/otp/*`) can all observe the same count below the threshold and bypass protection. If Redis disconnects (`bootstrap.go` logs a warning and continues with `nil` Redis), HTTP-level rate limiting vanishes completely.
- **Verification:** Inspect `ratelimit.go:31-62`; benchmark with 50 parallel requests against an endpoint capped at 5/min against Redis/miniredis.
- **Recommended solution:** Replace the `GET`/`SET`/`INCR` sequence with a single atomic Lua script (or `INCR` + `EXPIRE` on count==1). For auth/OTP endpoints, fail closed or fall back to an in-memory/Postgres limiter when Redis is unavailable.
- **Priority:** P0 (Immediate).

---

### High Findings

#### H-01. Missing `/api/v1/cron/sync` endpoint referenced by root Vercel cron config
- **Finding:** Root `vercel.json` schedules a daily cron job (`0 2 * * *`) calling `/api/v1/cron/sync`, but no matching route exists anywhere in `backend/internal/`.
- **Evidence:** `vercel.json:24-29`; grep for `cron` across `backend/internal/` returns zero matches.
- **Why it matters:** Scheduled production sync jobs will silently 404 every night (and if `vercel.json` isn't what's deployed, the config itself is misleading).
- **Verification:** `grep -rn "cron" backend/internal/`.
- **Recommended solution:** Either implement and authenticate `/api/v1/cron/sync` (with Vercel cron secret header verification) or remove the dead `crons` entry from `vercel.json`.
- **Priority:** P1.

#### H-02. Unprotected `?token=` JWT query parameter accepted on every authenticated endpoint
- **Finding:** `extractBearerToken` accepts a raw JWT via `?token=<jwt>` on **all** endpoints protected by `AuthMiddleware`, not just `<audio>` streaming endpoints.
- **Evidence:** `backend/internal/modules/auth/middleware.go:55-61`; `backend/cmd/api/main.go:92` only suppresses query-string logging on `/api/v1/ws`.
- **Why it matters:** Access tokens passed in URLs leak into HTTP access logs, reverse proxy logs, browser history, and `Referer` headers.
- **Verification:** Call `GET /api/v1/auth/me?token=<valid_access_token>` — returns 200 OK instead of 401.
- **Recommended solution:** Restrict `?token=` acceptance strictly to streaming/media routes (or migrate media streaming to short-lived single-use tickets / cookies), and scrub query strings from access logs globally on sensitive params.
- **Priority:** P1.

#### H-03. `player.RegisterPrivateRoutes` mounts `/admin/player/*` without `adminMW` (latent footgun)
- **Finding:** `player/routes.go` defines `RegisterPrivateRoutes` mounting `/admin/player/tracks/:id` and `/admin/player/tracks/:id/stream` with **only `authMW`** (no `adminMW`). Currently `internal/app/routes.go:138` calls `RegisterAdminRoutes` (which includes `adminMW`), so it is **not currently exploitable**, but leaving `RegisterPrivateRoutes` exported creates a serious privilege-escalation footgun.
- **Evidence:** `backend/internal/modules/player/routes.go:16-32`; `backend/internal/app/routes.go:138`.
- **Why it matters:** Any refactor or caller importing `RegisterPrivateRoutes` grants every authenticated user admin access to private/draft track playback and streaming.
- **Verification:** Compare lines 16–23 vs 25–32 in `backend/internal/modules/player/routes.go`.
- **Recommended solution:** Delete `RegisterPrivateRoutes` or rename and require `adminMW`.
- **Priority:** P1.

#### H-04. In-process `startPeriodicEnrichment` goroutine ignores `VERCEL=1` and `RUN_BACKGROUND_WORKERS`
- **Finding:** `RegisterRoutes` unconditionally launches `go c.startPeriodicEnrichment(enrichCtx)` on a 6-hour ticker inside the API process, ignoring both `RUN_BACKGROUND_WORKERS=false` and `VERCEL=1`.
- **Evidence:** `backend/internal/app/routes.go:223-229` (contrast with `cmd/api/main.go:138` which checks both flags before starting `WorkerContainer`).
- **Why it matters:** In multi-replica deployments, every API instance triggers duplicate enrichment runs every 6 hours with no distributed lock. On serverless, background goroutines are frozen/killed unpredictably after responses complete.
- **Verification:** Inspect `backend/internal/app/routes.go:222-230`.
- **Recommended solution:** Move periodic enrichment into `WorkerContainer` (`cmd/worker`) behind the existing worker lifecycle flags, or guard it with a Redis distributed lock.
- **Priority:** P1.

#### H-05. Data model duplication: play history (2 tables) & follows (3 tables) & WebSockets (2 routes)
- **Finding:** Verified overlap across domain modules (also documented in `backend/docs/audit/07-duplicates-and-inconsistencies.md`):
  - **Play history:** `listening_history` (`history` module) vs `play_history` (`library` module).
  - **Follows:** `artist_follows` (`follow`), `followed_artists` (`library`), `user_follows` (`social`).
  - **WebSockets:** Legacy `/api/v1/ws` + `/api/v1/ws/ticket` registered inline in `internal/app/routes.go:158-206` alongside `realtime.RegisterRoutes` (`/api/v1/realtime/ws`).
- **Evidence:** `backend/internal/app/routes.go:158-213`; `backend/docs/audit/07-duplicates-and-inconsistencies.md:1-35`.
- **Why it matters:** Split sources of truth cause analytics/recommendation drift, confusing frontend integration, and double maintenance cost.
- **Verification:** Inspect `backend/internal/app/routes.go` and compare `history`, `library`, `follow`, `social`, and `realtime` module routes.
- **Recommended solution:** Designate one canonical table/module per domain concept (e.g., `listening_history` for plays, `follow` for artist/user follows, `realtime` for WS) and deprecate/remove duplicates via an explicit migration plan.
- **Priority:** P1.

#### H-06. `StreamAdminTrack` bypasses `STREAM_MODE=redirect` and always proxies audio bytes
- **Finding:** `StreamTrack` checks `h.service.StreamMode() == "redirect"` and redirects 302 to a presigned S3 URL, whereas `StreamAdminTrack` never checks `StreamMode()` and always proxies audio bytes through Go via `streaming.Serve`.
- **Evidence:** `backend/internal/modules/player/handler.go:118-122` vs `handler.go:167-214`.
- **Why it matters:** On serverless platforms (Vercel) with strict response-size/duration limits, admin playback of larger audio files will time out or hit payload limits even when `STREAM_MODE=redirect` is configured.
- **Verification:** Compare `StreamTrack` and `StreamAdminTrack` in `backend/internal/modules/player/handler.go`.
- **Recommended solution:** Extract a shared helper or add the same `redirect` branch to `StreamAdminTrack`.
- **Priority:** P2.

#### H-07. Dead passwordless `auth.Service.Login` & `Register` code left in `auth` module
- **Finding:** `auth.Service.Login` (`service.go:129-148`) authenticates by phone string **with zero password or OTP check**, and `auth.Handler.Register` (`handler.go:80-100`) creates accounts without OTP verification. Neither is mounted in `auth/routes.go` (current routes are strictly `/auth/otp/*`), so this is **not an active vulnerability**, but dead unguarded credential paths inside `Service` are dangerous.
- **Evidence:** `backend/internal/modules/auth/service.go:86-148`, `backend/internal/modules/auth/handler.go:80-100`, `backend/internal/modules/auth/routes.go:11-26`.
- **Why it matters:** Future developers or tests calling `Service.Login` directly could inadvertently expose an authentication bypass.
- **Verification:** `grep -rn "\.Login(\|\.Register(" backend/internal/` to confirm no active callers.
- **Recommended solution:** Remove dead `Login` / `Register` methods (and `ForgotPasswordRequest` DTO) once confirmed unused by any test suite.
- **Priority:** P2.

---

### Medium Findings

#### M-01. API contract inconsistency: mixed `snake_case` / `camelCase` JSON tags and Swagger drift
- **Finding:** Within a single DTO file (`auth/dto.go`), request/response fields mix `camelCase` (`refreshToken`, `inviteCode`, `deviceId`, `isCurrent`, `userId`, `eventType`) and `snake_case` (`access_token`, `refresh_token`, `token_type`, `expires_in`, `is_active`, `email_verified`, `page_size`). Meanwhile, `backend/docs/audit/07-duplicates-and-inconsistencies.md` documents ~130 routes absent from `docs/swagger.json` plus HTTP method/path mismatches.
- **Evidence:** `backend/internal/modules/auth/dto.go:5-120`; `backend/docs/audit/07-duplicates-and-inconsistencies.md:56-61`.
- **Why it matters:** Breaks consistency for generated OpenAPI clients (`frontend/scripts/api-types.cjs`) and forces ad-hoc mapping on the frontend.
- **Verification:** Inspect `backend/internal/modules/auth/dto.go`.
- **Recommended solution:** Adopt a single JSON casing convention (`snake_case` or `camelCase`) for all new endpoints via ADR, and automate Swagger regeneration + diff check in CI.
- **Priority:** P2.

#### M-02. Duplicate middleware mounted in `cmd/api/main.go`
- **Finding:** The Gin engine mounts two RequestID middlewares (`middleware.RequestIDGin()` and `middleware.GinRequestID()`) and two 100 MB body-size middlewares (`middleware.BodyLimit(100*1024*1024)` and `middleware.MaxBodySize(100<<20)`). Also `gin.SetMode(gin.ReleaseMode)` is unconditionally hardcoded.
- **Evidence:** `backend/cmd/api/main.go:79-97`; `backend/internal/common/middleware/request_id.go:31-47`; `body_limit.go:13`; `ingress.go:10`.
- **Why it matters:** Redundant per-request overhead, unclear ownership of request IDs, and harder debugging locally.
- **Verification:** Read `backend/cmd/api/main.go:78-97`.
- **Recommended solution:** Consolidate into one RequestID middleware and one configurable ingress body-size middleware; derive Gin mode from `APP_ENV`.
- **Priority:** P2.

#### M-03. `CORS` middleware reflects arbitrary `Access-Control-Request-Headers` and logs every OPTIONS request at `INFO`
- **Finding:** For allowed origins, `CORS` echoes whatever `Access-Control-Request-Headers` header the client sends instead of checking an allowlist, and writes an `INFO` log line on every preflight request.
- **Evidence:** `backend/internal/common/middleware/cors.go:39-54`.
- **Why it matters:** Excessive log volume/cost in production and overly permissive preflight header reflection.
- **Verification:** Read `backend/internal/common/middleware/cors.go:25-60`.
- **Recommended solution:** Enforce an explicit allowlist of request headers and downgrade preflight logging to `Debug`.
- **Priority:** P2.

#### M-04. Monolithic DI container (`container.go` = 1,043 lines) and mixed DB access (`pgxpool` + `sqlx`)
- **Finding:** `backend/internal/app/container.go` is 1,043 lines long and wires all 38 modules manually. Repositories inconsistently receive either `*pgxpool.Pool` or `*sqlx.DB` (via `stdlib.OpenDBFromPool(c.App.DB)` in `worker_container.go:70`).
- **Evidence:** `wc -l backend/internal/app/container.go` (`1043`); `backend/internal/app/worker_container.go:69-71`.
- **Why it matters:** High merge-conflict surface, harder unit testing/isolation, and subtle differences in placeholder/error/transaction semantics between `pgx` and `sqlx`.
- **Verification:** Check line count and `stdlib.OpenDBFromPool` usage.
- **Recommended solution:** Split `container.go` by domain group (`container_core.go`, `container_catalog.go`, `container_social.go`, etc.) and standardize new repositories on `pgxpool` directly.
- **Priority:** P3.

#### M-05. 13 of 38 domain modules have zero unit tests
- **Finding:** The following modules contain zero `*_test.go` files: `cacheadmin`, `contribution`, `covers`, `creator`, `dashboard`, `features`, `follow`, `health`, `importcmd`, `moderation`, `permissions`, `reactions`, `reputation`.
- **Evidence:** Verified via `find` loop across `backend/internal/modules/*/`.
- **Why it matters:** Critical authorization/admin surfaces (`permissions`, `moderation`, `cacheadmin`) and write paths (`contribution`, `follow`, `reactions`, `importcmd`) lack regression safety nets.
- **Verification:** Check for `*_test.go` files inside the 13 directories listed above.
- **Recommended solution:** Prioritize table-driven unit + handler tests for `permissions`, `moderation`, `follow`, and `cacheadmin` first, raising the CI coverage gate incrementally from 30% to 50%.
- **Priority:** P2.

#### M-06. `StreamTrack` / `StreamAdminTrack` lack `nil` checks and `player/stream.go` is dead/duplicate
- **Finding:** `backend/internal/modules/player/stream.go` defines `detectAudioContentType` and `setStreamingHeaders` alongside the canonical `internal/platform/streaming/stream.go` helper (which properly implements `RangeReadSeeker` + `http.ServeContent`).
- **Evidence:** `backend/internal/modules/player/stream.go:1-48` vs `backend/internal/platform/streaming/stream.go:1-200`.
- **Why it matters:** Confuses maintainers about where streaming headers and Range logic actually live.
- **Verification:** Grep references to `detectAudioContentType` and `setStreamingHeaders` in `backend/internal/modules/player/`.
- **Recommended solution:** Confirm no callers remain and remove `player/stream.go` (or move any still-used helpers into `internal/platform/streaming`).
- **Priority:** P3.

#### M-07. Go version mismatch across `go.mod` vs Dockerfiles vs docs
- **Finding:** `backend/go.mod` specifies `go 1.27.4`, while `backend/Dockerfile` and root `Dockerfile` pin `golang:1.25.9-alpine` and `.github/workflows/go.yml` pins `1.20`.
- **Evidence:** `backend/go.mod:3`, `backend/Dockerfile:2`, `Dockerfile:3`, `.github/workflows/go.yml:21`.
- **Why it matters:** Container builds can fail on newer stdlib/language syntax or silently trigger Go toolchain auto-downloads during Docker builds.
- **Verification:** Inspect those four lines.
- **Recommended solution:** Align all Dockerfiles, CI workflows, and `AGENTS.md` to the exact Go version in `backend/go.mod`.
- **Priority:** P2.

---

### Low Findings

#### L-01. `backend/docker-compose.yml` references missing `Dockerfile.worker`
- **Finding:** `worker` service in `backend/docker-compose.yml:101-103` points to `Dockerfile.worker`, which does not exist in `backend/`. (The unified `backend/Dockerfile` already supports `ARG CMD_DIR=worker`.)
- **Evidence:** `backend/docker-compose.yml:100-104` vs `ls backend/` directory listing.
- **Why it matters:** `docker compose up` in `backend/` fails to build the worker image.
- **Recommended solution:** Change `backend/docker-compose.yml` worker build to use `Dockerfile` with `args: { CMD_DIR: worker }`.
- **Priority:** P3.

#### L-02. Unnecessary `time.Sleep(100 * time.Millisecond)` at end of `main()`
- **Finding:** Both `cmd/api/main.go:179` and `cmd/worker/main.go:54` sleep 100ms after graceful shutdown completes.
- **Evidence:** `backend/cmd/api/main.go:179`, `backend/cmd/worker/main.go:54`.
- **Why it matters:** Minor code smell; proper log flushing should use `log.Sync()` instead of an arbitrary sleep.
- **Recommended solution:** Replace with `defer func() { _ = log.Sync() }()`.
- **Priority:** P4.

#### L-03. Large compiled binaries sitting in `backend/` working directory
- **Finding:** `backend/api` (~90 MB) and `backend/worker` (~70 MB) exist on disk in `backend/`.
- **Evidence:** Directory listing of `backend/`.
- **Why it matters:** Clutters local workspace and risks accidental inclusion in Docker build contexts if `.dockerignore` is incomplete.
- **Recommended solution:** Remove local stale binaries and ensure `.dockerignore` excludes `api`, `worker`, `bin/`, and `tmp/`.
- **Priority:** P4.

---

## 3. Domain-by-Domain Verification Notes

| Area | Verified Status |
|---|---|
| **Auth / OTP / Sessions** | Solid core: JWT HS256, JTI blocklist, `sid` session revocation check, per-request DB user status/role lookup (`auth/middleware.go`), rotating refresh tokens with reuse grace window & LRU eviction (`auth/service.go`), HMAC-hashed OTP codes, Kavenegar adapter with circuit breaker. Gaps: `?token=` too broad (`H-02`), dead passwordless `Login`/`Register` (`H-07`). |
| **Streaming & Range Requests** | `internal/platform/streaming/stream.go` properly implements lazy `RangeReadSeeker` backed by `Storage.GetObjectRange` + `http.ServeContent` (supports `206 Partial Content`, `HEAD`, `ETag`, `Last-Modified`, `Cache-Control`, concurrent limiter). Gap: `StreamAdminTrack` skips redirect mode (`H-06`). |
| **Pagination** | `internal/common/pagination/pagination.go` provides standardized `Params`/`Meta` with `MaxLimit = 100`, and `home/new-releases` uses keyset pagination. Other modules are not yet uniformly migrated. |
| **Database & Pooling** | `pgxpool` configured cleanly (`MaxConns=10` local / `4` on `VERCEL=1`, `MinConns=1`, `MaxConnLifetime=1h`, `MaxConnIdleTime=30m`). 82 Goose migrations. Key gap: non-transactional `upload.CreateDraft` (`C-01`). |
| **Search** | `internal/modules/search/` includes Persian normalization (`persian.go`, `persian_test.go`), ranking (`ranking.go`, `ranking_test.go`), unit + integration tests. |
| **Observability** | Zap structured logging, Prometheus `/metrics`, OTel tracing (`otelgin` + OTLP/stdout), Sentry error tracking wired in `cmd/api/main.go`. |
| **Unverified Live Risks** | Real Neon query plans (N+1 detection requires runtime query logs or `EXPLAIN ANALYZE`), live Redis availability in production, live OpenSearch cluster status, payment gateway runtime behavior (IDPay/Zarinpal). |

---

## 4. Top 10 Backend Priorities

1. **[C-01]** Fix `upload.Service.CreateDraft` to use UUID/ULID IDs and a single DB transaction (`SELECT ... FOR UPDATE`) for slot checks & increments.
2. **[C-02]** Make `RateLimitIP` / `RateLimitOptional` atomic in Redis (Lua script or `INCR`+`EXPIRE`) and define safe fail behavior when Redis is unavailable.
3. **[H-01]** Implement or remove the `/api/v1/cron/sync` Vercel cron target.
4. **[H-02]** Restrict `?token=` JWT extraction strictly to media/streaming routes (or switch to short-lived tickets) and prevent token leakage in access logs.
5. **[H-03]** Remove or protect dead `player.RegisterPrivateRoutes` (which lacks `adminMW`).
6. **[H-04]** Move `startPeriodicEnrichment` out of `RegisterRoutes` into `WorkerContainer` (or add a distributed lock).
7. **[H-05]** Consolidate duplicated play-history tables, follow tables, and dual WebSocket endpoints (`/ws` vs `/realtime/ws`).
8. **[H-06]** Add `STREAM_MODE=redirect` support to `StreamAdminTrack`.
9. **[M-05]** Add unit/handler tests to the highest-risk untested modules (`permissions`, `moderation`, `follow`, `cacheadmin`, `importcmd`).
10. **[M-02 / M-07 / L-01]** Remove duplicate RequestID/body-limit middlewares, remove dead passwordless `auth.Service.Login`, align Go version across `go.mod`/Dockerfiles/CI, and fix `backend/docker-compose.yml` worker build.
