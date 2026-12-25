# MUSE — Phase 1.5: Security, Performance & Quality Audit

> **Date:** 2026-12-25  
> **Scope:** Cross-platform read-only audit of `backend/`, `frontend/`, `moja-ml-service/`, Dockerfiles, compose stacks, Vercel configs, and GitHub Actions workflows.  
> **Safety Note:** No production systems were probed or load-tested, no destructive tests were executed, no configs were changed, and no secret values are exposed. **No performance numbers are invented** — where benchmarking requires a live/staging environment, the required measurement is specified.

---

## 1. Security Audit

### 1.1 Verified Positive Security Controls
- **No XSS sinks in Vue templates/scripts:** `grep` for `v-html`, `innerHTML`, `outerHTML`, `document.write`, `eval(`, `new Function(` across `frontend/src/` returned only one safe reset (`useDocumentPictureInPicture.ts:77`: `pip.document.body.innerHTML = ''`).
- **Strong HTTP security headers:** `backend/internal/common/middleware/security.go:5-30` sets `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, HSTS, `Referrer-Policy`, `Permissions-Policy`, `CORP`, `COOP`, and a CSP.
- **ML webhook authentication:** `backend/internal/common/middleware/hmac_verify.go:26-70` fails closed when secret is empty, enforces a `±5 min` replay window, and compares signatures with `hmac.Equal`.
- **Auth middleware hardening:** `backend/internal/modules/auth/middleware.go` validates JTI blocklist, `sid` session revocation, and per-request DB user status & role (demotions take effect immediately).
- **Parameterized SQL:** Audited `fmt.Sprintf` SQL hits use `$1`/`$N` placeholders; `exec.CommandContext` calls pass argument slices (no shell invocation).
- **PWA caching safety:** `frontend/vite.config.ts` restricts Workbox runtime caching to public catalog/lyrics routes and excludes private APIs and audio streams.
- **Non-root containers:** Root `Dockerfile`, `backend/Dockerfile`, and `moja-ml-service/Dockerfile` all run as non-root `appuser`.

### 1.2 Security Findings

| ID | Severity | Area | Finding & Evidence | Impact | Recommended Mitigation |
|---|---|---|---|---|---|
| **SEC-01** | **Critical** | API Security / OTP Abuse | Non-atomic `GET`/`SET`/`INCR` TOCTOU race in `RateLimitIP` & `RateLimitOptional`, and fail-open when Redis is `nil` (`backend/internal/common/middleware/ratelimit.go:22-116`). | Burst requests bypass HTTP rate limits on `/auth/refresh` and `/auth/otp/*`; Redis outage disables HTTP rate limiting completely. | Replace with atomic Redis Lua script (`INCR` + `EXPIRE`); fail closed or use fallback limiter on auth/OTP routes. |
| **SEC-02** | **High** | Auth / Token Storage | `access_token` and `refresh_token` stored in **both** `localStorage` and JS-readable cookies (`secure: true`, non-`HttpOnly`) (`frontend/src/stores/user-auth.ts:152-176`). | Doubles XSS token-theft surface; `secure: true` breaks silently on plain HTTP local/LAN dev. | Move refresh tokens to backend-set `HttpOnly; Secure; SameSite=Lax` cookies; keep access token in memory only (or single documented mobile mechanism). |
| **SEC-03** | **High** | Auth / Token Leakage | `extractBearerToken` accepts `?token=<jwt>` on **every** authenticated route (`backend/internal/modules/auth/middleware.go:55-61`), while `main.go:92` only suppresses query-string logging on `/api/v1/ws`. | Access tokens in URLs leak into server/proxy logs, browser history, and `Referer` headers. | Restrict `?token=` strictly to media/streaming routes (or use short-lived tickets) and scrub sensitive query params from logs. |
| **SEC-04** | **High** | Secrets Hygiene | Historical `.env` secrets noted in `backend/docs/agent/STATE.md` (rotation pending human action). Additionally, `frontend/.env.android` and `frontend/.env.vercel` are **tracked in Git** (`git -C frontend ls-files`). | Exposure of rotated/unrotated credentials in Git history or future accidental secret commits in tracked `.env.*` files. | Complete rotation of any historical secrets (human-only); audit & untrack non-example `.env.*` files if they hold sensitive values. |
| **SEC-05** | **High** | Authorization (Latent) | Exported `player.RegisterPrivateRoutes` mounts `/admin/player/*` with only `authMW` (no `adminMW`) (`backend/internal/modules/player/routes.go:16-23`). Not currently called by `internal/app/routes.go:138`. | Latent privilege-escalation footgun if ever wired during refactoring. | Delete `RegisterPrivateRoutes` or require `adminMW`. |
| **SEC-06** | **Medium** | Mobile Transport | `frontend/capacitor.config.ts:6,12` enables `allowMixedContent: true` and `cleartext: true`. | Allows insecure HTTP / mixed-content traffic inside the Android WebView. | Disable `cleartext` and `allowMixedContent` for release builds (restrict cleartext to debug network security config only). |
| **SEC-07** | **Medium** | Auth (Latent) | Dead unmounted passwordless `auth.Service.Login` & `Handler.Register` (`backend/internal/modules/auth/service.go:86-148`). | Footgun if future code invokes `Service.Login` directly. | Remove dead legacy passwordless methods and unused DTOs. |
| **SEC-08** | **Medium** | CORS | `backend/internal/common/middleware/cors.go:39-43` reflects arbitrary `Access-Control-Request-Headers` on preflight for allowed origins. | Overly permissive preflight header reflection; INFO-level log noise on every OPTIONS. | Enforce an explicit allowed-headers list; log preflights at `Debug`. |
| **SEC-09** | **Medium** | SSRF (Requires Verification) | `importcmd` invokes `yt-dlp` via `exec.CommandContext` (`backend/internal/modules/importcmd/worker/worker.go:77,114`, `service.go:242,279`). | Potential SSRF if admin/user URLs can target `127.0.0.1`, RFC1918, or cloud metadata endpoints (`169.254.169.254`). | Verify/enforce strict `http`/`https` scheme + private/loopback IP blocking prior to invoking `yt-dlp`. |
| **SEC-10** | **Low** | Local Infra Exposure | `backend/docker-compose.yml` binds Postgres `5432:5432` and Redis `6379:6379` (no password + broken healthcheck `redis-cli -a ping`). Root `docker-compose.yml` exposes MinIO `9000`/`9001` with default `minioadmin:minioadmin`. | Unsafe if compose files are ever copied directly to a public VPS. | Bind dev DB/Redis/MinIO ports to `127.0.0.1:` and require non-default passwords via env. |
| **SEC-11** | **Low** | Dynamic Table/Column SQL (Defense-in-Depth) | `backend/internal/modules/contribution/repository.go:439,464,494` interpolates `table`/`column` via `fmt.Sprintf`. | Safe only if callers strictly allowlist `table`/`column` (verify before launch). | Confirm strict allowlist `switch` inside repository methods. |

---

## 2. Performance Audit

> No synthetic or guessed latency/throughput numbers are reported below. Required measurements are listed instead.

| ID | Severity | Area | Risk & Evidence | Required Measurement / Benchmark | Mitigation |
|---|---|---|---|---|---|
| **PERF-01** | **High** | Frontend Load | Main JS bundle is **`1.7 MB`** (`frontend/dist/assets/index-yLxO8Idr.js`, total `dist/assets/` = `5.5 MB`, CSS = `381 KB`). No `manualChunks` in `frontend/vite.config.ts`. | Lighthouse mobile (4G throttled): LCP, INP, TTFB, TBT, JS parse time. | Split vendor/PrimeVue chunks, lazy-load heavy admin/editor routes, lower `chunkSizeWarningLimit`. |
| **PERF-02** | **High** | API / Client Timeout | Default Axios timeout is **`1500` ms** (`frontend/src/plugins/client/client.ts:4`). | Measure Vercel Go cold-start & p95/p99 latency on `/api/v1/home`, `/search`, `/player/tracks/:id`. | Raise default timeout to `15000–30000` ms. |
| **PERF-03** | **Medium** | Audio Proxy Streaming | `RangeReadSeeker.Read` (`backend/internal/platform/streaming/stream.go:130-143`) opens a `Storage.GetObjectRange` with `want := int64(len(p))` when `r.reader == nil` — potentially causing excessive small S3 round-trips in `proxy` mode. | Benchmark TTFB & S3 GET call count for a 5 MB MP3 under `STREAM_MODE=proxy` vs `redirect`. | Use `STREAM_MODE=redirect` in production and add read-ahead buffering (e.g., 256 KiB–1 MiB) for `proxy` mode. |
| **PERF-04** | **Medium** | Navigation Latency | `auth-guard.ts:47-61` calls `getMyAccess()` uncached on every route with `meta.requiresPermission`. | Track network calls per navigation in Playwright/DevTools. | Cache permissions in Pinia store with TTL and invalidate on auth/role changes. |
| **PERF-05** | **Medium** | Serverless DB & Queries | `pgxpool` capped at `MaxConns=4` on `VERCEL=1` (`backend/internal/platform/database/postgres.go:20-23`). Live N+1 / slow queries cannot be detected statically. | Capture Neon `pg_stat_statements` top 10 queries by total time and inspect `EXPLAIN ANALYZE` on home/search/library endpoints. | Add missing composite indexes based on real query plans; keep Neon pooled URL active. |

---

## 3. Reliability Issues

| ID | Severity | Issue & Evidence | Impact | Mitigation |
|---|---|---|---|---|
| **REL-01** | **Critical** | `upload.Service.CreateDraft` (`backend/internal/modules/upload/service.go:37-76`) uses deterministic colliding PK (`draft_<user>_<used+1>`) outside a DB transaction. | Concurrent upload races cause 500s, PK collisions, or `MaxSlots` bypass. | Switch to UUID/ULID PK and wrap check + increment + insert in one DB transaction (`SELECT ... FOR UPDATE`). |
| **REL-02** | **Critical** | `request-factory.ts:116-129` clears auth state and redirects to login on **any** HTTP `403`. | Single permission denial destroys the active user session. | Only force logout on explicit session-revoked/account-disabled codes. |
| **REL-03** | **High** | `auth-guard.ts:57-59` redirects to `/auth` on any `getMyAccess()` error. | Transient 500/offline errors look like forced logouts. | Show recoverable inline error state instead of redirecting. |
| **REL-04** | **High** | `startPeriodicEnrichment` runs inside `RegisterRoutes` (`backend/internal/app/routes.go:223-229`), ignoring `VERCEL=1` and `RUN_BACKGROUND_WORKERS=false`. | Duplicate 6h runs across replicas; unpredictable kills on serverless. | Move into `WorkerContainer` (`cmd/worker`) or guard with distributed lock. |
| **REL-05** | **High** | `StreamAdminTrack` (`backend/internal/modules/player/handler.go:167-214`) always proxies audio even when `STREAM_MODE=redirect`. | Serverless timeouts/payload limits on admin track previews. | Add `redirect` branch matching `StreamTrack`. |
| **REL-06** | **Medium** | Realtime WS features fall back to 5s REST polling on `*.vercel.app` (`frontend/src/services/socket/client.ts:24-35`). | Higher baseline API load & degraded live-room/stage experience. | Keep live-room/stage features flagged behind beta or host WS on Fly.io/VPS. |
| **REL-07** | **Low** | `main()` sleeps 100ms after shutdown (`cmd/api/main.go:179`, `cmd/worker/main.go:54`). | Arbitrary delay instead of flushing logger. | Replace with `defer func() { _ = log.Sync() }()`. |

---

## 4. QA, Testing & Minimum Launch Suite

### 4.1 Current Test Snapshot (Verified)
- **Backend:** `93` `*_test.go` files; **13 of 38 modules have zero tests** (`cacheadmin`, `contribution`, `covers`, `creator`, `dashboard`, `features`, `follow`, `health`, `importcmd`, `moderation`, `permissions`, `reactions`, `reputation`). CI coverage gate is `>= 30%`.
- **Frontend:** `21` unit test files (**only `2` component tests**), `6` Playwright E2E specs (`tests/e2e/`). **No frontend CI workflow.**
- **ML Service:** `22` `test_*.py` files; local `.venv` reported corrupted in `STATE.md`.

### 4.2 Minimum Test Suite Required Before Public Launch
1. **Auth & Security Regression:** Phone+OTP request/verify/resend/complete, refresh rotation & reuse detection, logout invalidation, `403` permission denial (verifies user stays logged in!), rate-limit burst concurrency test.
2. **Upload & Media:** Concurrent `CreateDraft` race test (`-race`), upload file validation/size rejection, streaming `200`/`206 Range`/`302 redirect` tests for both public & admin endpoints.
3. **Core User Journeys (Playwright E2E):** Guest Home playback → OTP login → Search (Persian + English) → Track play/pause/next/prev/seek → Create playlist & add/remove track → Logout.
4. **Contract & Build Gates:** Swagger regeneration check, `frontend` CI (`typecheck`, `lint`, `test:unit:run`, `build-only`), and `@playwright/test` moved to `devDependencies`.
5. **Accessibility Baseline:** Automated `@axe-core/playwright` check on Home, Search, Auth, Library, and FullscreenPlayer (keyboard focus visibility & contrast).

---

## 5. Deployment & Operations Risks

| ID | Severity | Risk & Evidence | Mitigation |
|---|---|---|---|
| **OPS-01** | **High** | Root `.github/workflows/{ci,deploy,go}.yml` lack `submodules: recursive`, run Go at root (no `go.mod`), reference missing `Dockerfile.worker`, and use mismatched Go (`1.20`/`1.25`) & Python (`3.11`) versions. | Rewrite or remove broken root workflows; rely on per-submodule CI (`backend/.github/workflows/ci.yml` + new `frontend/.github/workflows/ci.yml`). |
| **OPS-02** | **High** | Root `vercel.json` builds `./cmd/api` (missing at root) and schedules `/api/v1/cron/sync` (route not found in `backend/internal/`). | Clarify/fix Vercel repo root config and remove or implement `/api/v1/cron/sync`. |
| **OPS-03** | **High** | `frontend/` has **no CI workflow** and **2 unpushed Android commits** (`aeb46ec`, `397751a`), leaving parent submodule pointer drifted (`+397751a`). | Add frontend CI and cleanly push/reconcile submodule pointer. |
| **OPS-04** | **Medium** | Toolchain drift: `backend/go.mod` specifies `go 1.27.4` while Dockerfiles/docs specify `1.25.9`. | Align all Dockerfiles, CI, and docs to `backend/go.mod`. |
| **OPS-05** | **Medium** | `backend/docker-compose.yml` references non-existent `Dockerfile.worker`. | Point worker build to `Dockerfile` with `ARG CMD_DIR=worker`. |
| **OPS-06** | **Medium** | Backup, restore drill, and rollback procedures for Neon Postgres & S3 are **not documented/verified** in inspected files. | Document Neon PITR/backup retention, S3 versioning, and API/frontend rollback steps before launch. |

---

## 6. Pre-Launch Checklist

- [ ] Fix `SEC-01` (atomic rate limiter) and `REL-01` (`upload.CreateDraft` transaction + UUID PK)
- [ ] Fix `REL-02` (`403` no longer destroys session) and `REL-03` (`auth-guard` error handling)
- [ ] Fix `SEC-02` (single token storage strategy) and `SEC-03` (restrict `?token=` to streaming)
- [ ] Complete `SEC-04` (historical secret rotation + audit tracked `frontend/.env.*`)
- [ ] Fix `SEC-05` / `SEC-07` (remove dead `RegisterPrivateRoutes` and passwordless `Login`)
- [ ] Fix `PERF-01` (`1.7 MB` bundle split) and `PERF-02` (`1500` ms default Axios timeout)
- [ ] Fix `OPS-01` / `OPS-02` / `OPS-03` (working backend & frontend CI, reconciled submodule pointer, valid Vercel config & cron)
- [ ] Disable `allowMixedContent` / `cleartext` for Android release builds (`SEC-06`)
- [ ] Run minimum pre-launch test suite + Neon backup/restore verification + Lighthouse mobile check

---

## 7. Prioritized Pre-Launch Risk Register

| Rank | ID | Severity | Risk Summary | Owner |
|---|---|---|---|---|
| 1 | SEC-01 | **Critical** | Non-atomic rate limiter TOCTOU race & fail-open when Redis is unavailable | Backend |
| 2 | REL-01 | **Critical** | `upload.CreateDraft` deterministic PK collision & non-transactional slot race | Backend |
| 3 | REL-02 | **Critical** | Any HTTP `403` forces logout and clears user session | Frontend |
| 4 | SEC-04 | **High** | Pending historical `.env` secret rotation + tracked `frontend/.env.*` files | Infra / Human |
| 5 | SEC-02 | **High** | Dual token persistence (`localStorage` + non-`HttpOnly` cookies) | Frontend + Backend |
| 6 | SEC-03 | **High** | `?token=` JWT accepted on all authenticated routes | Backend |
| 7 | OPS-01/02/03 | **High** | Broken root CI/Vercel configs, missing frontend CI, drifted submodule | DevOps |
| 8 | PERF-01/02 | **High** | `1.7 MB` main JS bundle + `1500` ms default Axios timeout | Frontend |
| 9 | REL-04/05 | **High** | In-process enrichment goroutine ignores serverless flags; `StreamAdminTrack` skips redirect | Backend |
| 10 | SEC-05 | **High** | Dead exported `player.RegisterPrivateRoutes` lacks `adminMW` | Backend |
