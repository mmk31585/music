# MUSE — Phase 1.1: Repository & Project Discovery

> **Date:** 2026-12-25  
> **Scope:** Read-only architectural discovery of the local workspace (`/mnt/windows/nvme0n1p6/projects/music`) covering all accessible repositories without cloning, modifying source code, installing dependencies, or exposing secrets.  
> **Evidence Policy:** Every finding cites concrete file paths or git metadata. Claims from existing docs that were not re-verified at runtime are explicitly flagged as **Unverified / Documented Only**.

---

## 1. Repository Structure

### 1.1 What This Repository Actually Is

The main repository (`https://github.com/mmk31585/music.git`) is a **parent umbrella repository (meta-repo)** — **not** a pure monorepo containing all source code directly:

| Path | Git Relationship | Remote Origin | Branch / HEAD | Sync State vs `origin/main` |
|---|---|---|---|---|
| `.` (root) | Parent umbrella repository | `https://github.com/mmk31585/music.git` | `main` @ `32d182d` | `0` ahead / `0` behind; working tree shows `M frontend` |
| `backend/` | **Git submodule** (`.gitmodules`) | `https://github.com/mmk31585/music-backend.git` | `main` @ `6023e32` | `0` ahead / `0` behind; clean working tree |
| `frontend/` | **Git submodule** (`.gitmodules`) | `https://github.com/mmk31585/music-frontend.git` | `main` @ `397751a` | **2 commits ahead** of `origin/main` (`c151f21`); clean working tree; parent submodule pointer is out of sync (`+397751a`) |
| `moja-ml-service/` | **Tracked directly inside parent repo** (NOT a submodule) | Inherits `music.git` | Same as root | Co-located Python FastAPI/Celery service |
| `frontend/android/` | Capacitor Android project inside `frontend/` submodule | Inherits `music-frontend.git` | Added in local commits `aeb46ec` & `397751a` | **Not yet pushed to `origin/main`** |

**Evidence:** `.gitmodules`, `git submodule status`, `git status -s`, `git -C backend remote -v`, `git -C frontend remote -v`, `git -C frontend log --oneline origin/main..HEAD`.

### 1.2 Repository Relationship Diagram

```mermaid
flowchart TB
    subgraph PARENT["Parent Repo: mmk31585/music (main @ 32d182d)"]
        direction TB
        R_CFG["docker-compose.yml / Dockerfile / vercel.json"]
        R_CI[".github/workflows/{ci,deploy,go}.yml"]
        R_DOCS["README.md / AGENTS.md / docs/"]
        ML["moja-ml-service/ (Python FastAPI + Celery)"]
    end

    subgraph BE["Submodule: backend/ -> mmk31585/music-backend (main @ 6023e32)"]
        direction TB
        BE_CMD["cmd/{api,worker,migrate}"]
        BE_INT["internal/{app,common,config,modules,pkg,platform,testutil,workers}"]
        BE_MIG["migrations/ (82 SQL files, up to 000083)"]
        BE_CI[".github/workflows/ci.yml"]
        BE_CFG["Dockerfile / docker-compose.yml / fly.toml / Makefile"]
    end

    subgraph FE["Submodule: frontend/ -> mmk31585/music-frontend (main @ 397751a, +2 unpushed)"]
        direction TB
        FE_SRC["src/ (Vue 3 SPA + Pinia + Tailwind + PrimeVue)"]
        FE_AND["android/ (Capacitor Android — unpushed)"]
        FE_CFG["vite.config.ts / capacitor.config.ts / vercel.json / Dockerfile"]
        FE_CT["contracts/ (pinned OpenAPI spec)"]
    end

    PARENT -->|"git submodule (in sync)"| BE
    PARENT -->|"git submodule (DRIFT: +397751a)"| FE
    FE -->|"vercel.json rewrite /api/* -> music-three-coral.vercel.app"| BE_DEPLOY["Deployed Go API (Vercel)"]
    FE -.->|"No .github/workflows in frontend/"| FE_CI_NONE["No standalone Frontend CI"]
    BE -->|"HTTP + HMAC webhooks"| ML
```

### 1.3 Applications, Services, and Major Modules

1. **Backend API (`backend/cmd/api/main.go`)** — Go/Gin HTTP server exposing `/api/v1/*`, `/healthz`, and `/swagger/*`.
2. **Backend Background Worker (`backend/cmd/worker/main.go`)** — Standalone Go worker process wired via `backend/internal/app/worker_container.go`.
3. **Backend Migration Runner (`backend/cmd/migrate/main.go`)** — One-shot Goose migration binary (referenced by `backend/Dockerfile` `migrate` stage).
4. **Backend Domain Modules (`backend/internal/modules/` — 38 modules):**  
   `ai`, `analytics`, `auth`, `browse`, `cacheadmin`, `catalog`, `contribution`, `covers`, `creator`, `dashboard`, `features`, `follow`, `gamification`, `health`, `history`, `home`, `importcmd`, `ingestion`, `library`, `lyrics`, `media`, `moderation`, `notification`, `permissions`, `player`, `playlist`, `public`, `queue`, `reactions`, `realtime`, `recommendation`, `reporting`, `reputation`, `search`, `social`, `subscription`, `upload`, `video`.
5. **Backend Platform Layer (`backend/internal/platform/` — 17 packages):**  
   `audio`, `cache`, `circuitbreaker`, `database`, `events`, `fuzzy`, `logger`, `metrics`, `opensearch`, `payment`, `sentry`, `sms`, `storage`, `streaming`, `tracing`, `web`, `ws`.
6. **Backend Workers (`backend/internal/workers/` — 4 packages):**  
   `analytics`, `analytics_retention`, `cleanup`, `recommendation` (plus `importcmd/worker` wired directly in `worker_container.go`).
7. **Frontend SPA (`frontend/src/`)** — Vue 3 + Vite 7 PWA with `pages/{admin,app,auth,errors,legal,onboarding}`, domain `components/`, `composables/`, `services/api/` (32+ API client domains), `stores/`, `router/`.
8. **Android Mobile App (`frontend/android/`)** — Capacitor 9 Android wrapper (`ir.muse.app`, `MUSE`) targeting the Vercel backend API via `.env.android` (local unpushed commits).
9. **ML Microservice (`moja-ml-service/`)** — FastAPI + Celery service providing Whisper transcription, audio feature extraction, cover optimization, video audio replacement, and HMAC callbacks to the Go API (`app/api/v1/{auth,covers,health,lyrics,router,similarity,videos}.py`, `app/domain/`, `app/infra/`, `app/workers/`).

### 1.4 Duplicate Code, Overlapping Responsibilities, and Structural Drift

| Area | Evidence | Impact |
|---|---|---|
| **Play history (2 tables & 2 API surfaces)** | `backend/docs/audit/07-duplicates-and-inconsistencies.md` — `listening_history` (`history` module) vs `play_history` (`library` module) | Divergent source of truth for play history & recommendations |
| **Follows (3 tables & 3 modules)** | `artist_follows` (`follow`), `followed_artists` (`library`), `user_follows` (`social`) per `backend/docs/audit/07-duplicates-and-inconsistencies.md` | Overlapping responsibilities and API ambiguity |
| **WebSocket endpoints (2 routes)** | `backend/internal/app/routes.go` registers legacy `/api/v1/ws` + `/api/v1/ws/ticket` **and** `realtime.RegisterRoutes` (`/api/v1/realtime/ws`) | Frontend falls back to `/api/v1/realtime/ws` when `VITE_WS_URL` is unset (`frontend/src/services/socket/client.ts`) |
| **Duplicate `docker-compose.yml` files (3)** | Root `docker-compose.yml`, `backend/docker-compose.yml`, `moja-ml-service/docker-compose.yml` | Divergent env vars (`DATABASE_SOURCE`/`DATABASE_URL` vs `POSTGRES_URL`), Redis healthchecks, and service names (`backend` vs `api`) |
| **Duplicate `AGENTS.md` / `AGENT.md` files (4)** | Root `AGENTS.md`, `backend/AGENTS.md`, `frontend/AGENTS.md`, `frontend/AGENT.md` | Conflicting Go versions (`1.25.9` in docs vs `1.27.4` in `go.mod`) and layout assumptions |
| **Stale `playlist_tracks` migrations** | `backend/migrations/000004`, `000040`, `000052` (noted in `backend/docs/audit/07-duplicates-and-inconsistencies.md`) | Schema confusion for new contributors |
| **Root `api` & `worker` binaries on disk** | `backend/api` (~90 MB) and `backend/worker` (~70 MB) exist in `backend/` directory | Local build artifacts bloating workspace |
| **Broken/duplicated CI workflows** | Root `.github/workflows/{ci,deploy,go}.yml` vs `backend/.github/workflows/ci.yml` | Root workflows run Go commands where no `go.mod` exists, omit `submodules: recursive`, and reference missing `Dockerfile.worker` |

---

## 2. Technology Stack Inventory

> **Note:** Versions below are verified directly from manifests (`backend/go.mod`, `frontend/package.json`, `moja-ml-service/pyproject.toml`, Dockerfiles, compose files). Where documentation disagrees with manifests, **the manifest value is shown and the drift is noted**.

### 2.1 Backend (`backend/`)

| Category | Technology | Verified Version / Source |
|---|---|---|
| Language | Go | **`go 1.27.4`** in `backend/go.mod` *(drift: `AGENTS.md` & Dockerfiles say `1.25.9`; root `go.yml` says `1.20`)* |
| HTTP Framework | Gin | `github.com/gin-gonic/gin v1.12.0` |
| Database / Driver | PostgreSQL / pgx / sqlx | `postgres:17`, `pgx/v5 v5.13.0`, `sqlx v1.4.0` |
| Migrations | Goose (embedded + CLI) | `github.com/pressly/goose/v3 v3.30.2` (82 SQL files up to `000083`) |
| Cache / PubSub / Streams | Redis / go-redis | `redis:8-alpine` (compose), `redis:7-alpine` (CI), `go-redis/v9 v9.24.1` |
| Search | OpenSearch Go client | `github.com/opensearch-project/opensearch-go v1.1.0` |
| Auth & Crypto | JWT HS256 / x/crypto | `golang-jwt/jwt/v5 v5.4.0`, `golang.org/x/crypto v0.59.0` |
| Storage | Local FS / AWS S3 SDK v2 (MinIO-compatible) | `aws-sdk-go-v2 v1.49.0`, `service/s3 v1.117.1`, `service/sts v1.54.0` |
| SMS / OTP | Kavenegar Go SDK | `github.com/kavenegar/kavenegar-go` (indirect in `go.mod`; fake/kavenegar providers in `internal/platform/sms`) |
| Audio Metadata | dhowden/tag, ffmpeg, yt-dlp, Node 22 | `dhowden/tag` in `go.mod`; `ffmpeg`, `yt-dlp_musllinux`, `node:22-alpine` in `backend/Dockerfile` |
| WebSockets | Gorilla WebSocket | `github.com/gorilla/websocket v1.5.3` |
| Observability | Zap, Prometheus, OpenTelemetry, Sentry | `zap v1.28.0`, `prometheus/client_golang v1.25.0`, `otel v1.47.0`, `sentry-go v0.50.0` |
| API Docs | Swaggo | `swaggo/swag v1.16.6`, `gin-swagger v1.6.1` |
| Testing | Testify, sqlmock, miniredis | `stretchr/testify v1.12.1`, `DATA-DOG/go-sqlmock v1.5.2`, `alicebob/miniredis/v2 v2.41.0` (93 `*_test.go` files) |
| Deployment Targets | Vercel, Fly.io, Docker Compose | Root `vercel.json`, `backend/fly.toml`, `docker-compose.yml`, `backend/docker-compose.yml` |

### 2.2 Frontend & Mobile (`frontend/`)

| Category | Technology | Verified Version / Source |
|---|---|---|
| Runtime / Language | Node.js / TypeScript | Node `^20.19.0 \|\| >=22.12.0`, TypeScript `~5.9.0` |
| Framework | Vue 3 (Composition API) | `vue ^3.5.28` |
| Build & PWA | Vite + vite-plugin-pwa | `vite ^7.3.1`, `vite-plugin-pwa ^1.3.0` |
| State & Routing | Pinia / Vue Router | `pinia ^3.0.4`, `vue-router ^4.6.3` |
| UI & Styling | PrimeVue + Tailwind CSS v4 | `primevue ^4.5.4`, `tailwindcss ^4.2.0`, `@primeuix/themes ^1.2.5`, `lucide-vue-next ^0.552.0` |
| HTTP & Validation | Axios / Zod | `axios ^1.13.5`, `zod ^4.3.6` |
| i18n | vue-i18n (RTL-first `fa-IR` / `en`) | `vue-i18n ^11.4.6` |
| Audio Metadata (client) | music-metadata-browser | `^2.5.11` |
| Mobile | Capacitor (Android) | `@capacitor/core ^9.2.1`, `@capacitor/android ^9.2.1`, `@capacitor/cli ^9.2.1` |
| API Codegen | openapi-typescript + swagger2openapi | `^7.13.0` / `^7.0.8` |
| Testing | Vitest + Playwright + MSW | `vitest ^4.1.9`, `@playwright/test ^1.65.1`, `msw ^2.15.0` (24 test/spec files found) |
| Linting / Quality | ESLint, oxlint, Stylelint, Prettier, knip, commitlint | See `frontend/package.json` |
| Deployment | Vercel (SPA + `/api/*` rewrite), Nginx (Docker) | `frontend/vercel.json`, `frontend/Dockerfile` |

### 2.3 ML Microservice (`moja-ml-service/`)

| Category | Technology | Verified Version / Source |
|---|---|---|
| Language / Packaging | Python + `uv` | `>=3.12` (`pyproject.toml`, `Dockerfile` uses `python:3.12-slim` + `uv:0.6.3`) |
| Web Framework | FastAPI + Uvicorn | `fastapi>=0.110`, `uvicorn[standard]>=0.29` |
| Async Queue | Celery + Redis | `celery[redis]>=5.3`, `redis>=5.0` |
| Database | SQLAlchemy async + asyncpg + pgvector + Alembic | `sqlalchemy[asyncio]>=2.0`, `pgvector>=0.2.5`, `alembic>=1.13` |
| Audio / ML | faster-whisper, librosa, scikit-learn, hazm, ffmpeg-python, Pillow | Optional `[audio]`: `openl3`, `tensorflow-cpu` (`pyproject.toml`) |
| Testing & Lint | pytest, pytest-asyncio, respx, ruff, mypy | 22 `test_*.py` files in `moja-ml-service/tests/` |

### 2.4 External Integrations

| Integration | Status in Code | Evidence |
|---|---|---|
| **Kavenegar SMS** | Implemented adapter + circuit breaker + fake fallback | `backend/internal/platform/sms/kavenegar/`, `backend/go.mod` |
| **AWS S3 / MinIO** | Implemented (static creds + STS AssumeRole / Vercel OIDC) | `backend/internal/platform/storage/s3.go` (referenced in `STATE.md`), `backend/.env.example`, `docker-compose.yml` |
| **MusicBrainz / Last.fm / Spotify / LRCLib** | Enrichment clients wired in `worker_container.go` | `backend/internal/modules/ingestion/enrichment/` |
| **OpenRouter (AI lyrics)** | Referenced in `backend/.env.example` — runtime usage **not re-verified** in this pass | `backend/.env.example` |
| **Payment Gateways (IDPay / Zarinpal)** | Platform package `internal/platform/payment/` exists; **sandbox creds unavailable / unverified at runtime** | `backend/docs/agent/STATE.md` |
| **OpenTelemetry (OTLP / stdout) & Sentry** | Wired in `backend/cmd/api/main.go` | `backend/cmd/api/main.go:56-75` |
| **yt-dlp + Node 22** | Installed in `backend/Dockerfile` for internet imports | `backend/Dockerfile:30-38` |

---

## 3. Architecture Discovery

### 3.1 High-Level System Architecture

```mermaid
flowchart LR
    USER["User Browser / PWA"] -->|"HTTPS"| FE_HOST["Frontend (Vercel SPA)\nmusic-frontend-umber-delta.vercel.app"]
    AND["Android App\n(Capacitor ir.muse.app)"] -->|"HTTPS (VITE_API_BASE_URL)"| API_HOST["Go/Gin API\n(Vercel: music-three-coral.vercel.app\nor Docker :8080)"]
    FE_HOST -->|"Rewrite /api/* (vercel.json)\nor Vite proxy /api/v1"| API_HOST
    FE_HOST -.->|"WS /api/v1/realtime/ws (ticket)\nFallback: 5s REST polling on *.vercel.app"| API_HOST

    subgraph BACKEND["Backend (music-backend)"]
        API_HOST --> PG[("PostgreSQL 17\n(Neon in prod / Docker in dev)")]
        API_HOST --> REDIS[("Redis\n(Cache, WS tickets, OTP limiter, streams)")]
        API_HOST --> OS[("OpenSearch\n(Optional search backend)")]
        API_HOST --> S3[("Storage\n(S3 / MinIO / Local FS)")]
        WORKER["Go Worker (cmd/worker)\nAnalytics, Retention, Recs,\nCleanup, Import"] --> PG
        WORKER --> REDIS
        WORKER --> S3
        WORKER --> EXT["Enrichment APIs\n(MusicBrainz, Last.fm,\nSpotify, LRCLib, yt-dlp)"]
        API_HOST --> SMS["Kavenegar SMS\n(OTP Provider)"]
    end

    subgraph ML["ML Service (moja-ml-service)"]
        ML_API["FastAPI (:8000)"] --> CEL["Celery Worker\n(Whisper, Features, Covers, Video)"]
        CEL --> ML_DB[("Postgres + pgvector")]
        CEL --> S3
        CEL -->|"HMAC Webhook callbacks\n/lyrics, /covers, /video internal routes"| API_HOST
    end

    API_HOST -->|"HTTP"| ML_API
```

### 3.2 Communication & Contract Flow
- **REST API:** Frontend uses Axios (`frontend/src/plugins/client/client.ts`) with `baseURL = import.meta.env.VITE_API_BASE_URL` and `withCredentials: true`. In production on Vercel, `frontend/vercel.json` rewrites `/api/(.*)` to `https://music-three-coral.vercel.app/api/$1`.
- **Timeout risk:** `frontend/src/plugins/client/client.ts:4` defaults `REQUEST_TIMEOUT` to **`1500` ms** if `VITE_API_TIMEOUT_MS` is unset — aggressive for serverless cold starts.
- **WebSockets / Realtime:** `frontend/src/services/socket/client.ts` fetches a single-use ticket (via Redis `GETDEL`) and connects to `VITE_WS_URL` or `<origin>/api/v1/realtime/ws`. On `*.vercel.app` hosts (where persistent WS upgrades are unsupported), it **silently degrades to 5-second REST polling**.
- **Contract pinning:** `frontend/contracts/` holds pinned OpenAPI files with `npm run api:types` / `api:pull` scripts, though `backend/docs/audit/07-duplicates-and-inconsistencies.md` documents **~130 routes missing from Swagger** and multiple method/path mismatches.

### 3.3 Authentication & Authorization Flow
- **Primary auth:** Email/password + JWT HS256 (access + refresh tokens with rotation & reuse detection/grace window). Session endpoints live under `/api/v1/sessions` (`backend/docs/agent/STATE.md`).
- **Phone + OTP auth:** Feature-flagged behind `AUTH_PHONE_OTP_ENABLED` (routes registered via `auth.RegisterOTPRoutes` in `backend/internal/app/routes.go:79`). Uses HMAC-hashed OTP codes (`AUTH_OTP_PEPPER`), Redis+Postgres abuse limiter (`internal/platform/sms/limiter`), and Kavenegar SMS adapter (or fake provider in dev).
- **Internal ML auth:** HMAC middleware (`c.MLServiceHMACMW`) protects internal callback routes for `lyrics`, `covers`, and `video`.
- **Known auth gaps (from prior backend audit, verify status in later phase):** `backend/docs/audit/00-summary.md` flags stateless access tokens (logout only revokes refresh session) and historically unauthenticated `/player/tracks/:id/stream`.

### 3.4 Database Architecture
- PostgreSQL 17 (Neon serverless pooled + unpooled URLs in production per `backend/.env.example`; Docker `postgres:17` locally).
- **82 Goose SQL migrations** in `backend/migrations/` (latest: `000083_add_cover_key_columns.sql`).
- Embedded migrations executed via `cmd/migrate` or optionally on startup when `AutoMigrate` is enabled (`backend/internal/app/bootstrap.go:38`).
- Separate ML Postgres database with `pgvector` configured in `moja-ml-service/pyproject.toml` and `alembic/`.

### 3.5 Media Storage & Delivery
- Pluggable storage interface (`backend/internal/platform/storage/`) supporting `local` filesystem (`uploads/`) and `s3` (AWS S3 / MinIO, supporting static keys or STS AssumeRole / Vercel OIDC).
- Recent backend commits (`46a1af0`–`6023e32`) shifted toward storing `cover_key` / `image_key` and resolving URLs at read time via the storage provider.
- Hybrid streaming model documented in `AGENTS.md` (`STREAM_MODE=redirect` for presigned S3 URLs in prod; `STREAM_MODE=proxy` locally). **Production `STREAM_MODE` value was not verified via live env.**

### 3.6 Background Jobs & Asynchronous Processes
- **Dedicated Go Worker (`backend/cmd/worker/main.go`):** runs `AnalyticsWorker`, `RecommendationWorker`, `CleanupWorker`, `AnalyticsRetentionWorker`, and `ImportWorker` (Redis Streams + `yt-dlp`).
- **In-process API goroutine:** `backend/internal/app/routes.go:223-229` still starts `c.startPeriodicEnrichment(enrichCtx)` on a **6-hour ticker directly inside the API process**, independent of `RUN_BACKGROUND_WORKERS`.
- **Vercel Cron:** root `vercel.json` declares a daily cron (`0 2 * * *`) hitting `/api/v1/cron/sync` — **route registration for `/api/v1/cron/sync` was NOT found in `backend/internal/app/routes.go`** (needs verification in later phase).
- **Celery Worker (`moja-ml-service/app/workers/`):** handles Whisper transcription, embedding extraction, cover optimization, and video processing, calling back to Go via HMAC-signed HTTP webhooks.

---

## 4. Project Health

### 4.1 Documentation & Guidelines
- Root `README.md` is **severely outdated**: describes a flat monorepo (`cmd/`, `internal/`, `migrations/`, `deployments/docker-compose.yml`, `scripts/dev.sh`, `Dockerfile.worker`) that no longer exists at root.
- `backend/docs/agent/STATE.md` and `backend/docs/agent/BACKLOG.md` are detailed and recently updated (up to Dec 2026), though `BACKLOG.md` still carries a footer date of `Jul 09 2026` alongside newer claims in `STATE.md`.
- `backend/docs/audit/` already contains a detailed 8-file backend audit (`00-summary.md`–`07-duplicates-and-inconsistencies.md`), some items of which have been partially fixed since (e.g., `cmd/api/main.go` now sets `router.MaxMultipartMemory = 100 << 20` and `middleware.RequestIDGin()` + `BodyLimit`).

### 4.2 TODO / FIXME Comments & Test Footprint

| Service | `TODO/FIXME/HACK/XXX` count | Test File Count | Notes |
|---|---|---|---|
| `backend/` | **10** (in `internal/**/*.go`) | **93** (`*_test.go`) | Go CI requires `>= 30%` coverage |
| `frontend/` | **4** (in `src/**/*.{ts,vue}`) | **24** (`.test.ts`/`.spec.ts`) | No `.github/workflows/` in `frontend/` |
| `moja-ml-service/` | **1** (in `app/**/*.py`) | **22** (`test_*.py`) | `.venv` reported corrupted in `STATE.md` |

### 4.3 Environment Files & Secrets Hygiene (No Secret Values Exposed)
- **Tracked `.env*` files verified via `git ls-files`:**
  - Root repo: `moja-ml-service/.env.example` (safe template)
  - `backend/`: `.env.example` (safe template; local `.env` is untracked)
  - **`frontend/`**: `.env.example`, `.env.vercel.example`, **AND `.env.android` + `.env.vercel` ARE tracked in Git**. Contents were **not** printed/audited here, but tracking non-example `.env.*` files is a hygiene/security risk.
- `backend/docs/agent/STATE.md` notes that historical commits once contained `.env` secrets and secret rotation remains a pending human-only task.

### 4.4 CI/CD & Deployment Configuration Health
- **`backend/.github/workflows/ci.yml`** is healthy in structure (runs `go vet`, `golangci-lint`, `gitleaks`, `trivy`, `postgres:17`, `goose`, `go test -race`, 30% coverage gate).
- **Root `.github/workflows/ci.yml` and `deploy.yml`** are **broken against the current repo layout**:
  - `actions/checkout@v4.2.2` does **not** pass `submodules: recursive`.
  - Go steps run at repository root where no `go.mod` exists.
  - Docker matrix references `Dockerfile.worker`, which **does not exist** in root or `backend/`.
  - `ml-lint` uses Python `3.11` while `moja-ml-service/pyproject.toml` requires `>=3.12`.
- **Root `.github/workflows/go.yml`** is a stale Go `1.20` starter workflow.
- **Root `vercel.json`** runs `go build -o bin/api ./cmd/api` from root (where `cmd/api` does not exist — it lives at `backend/cmd/api`).
- **`backend/docker-compose.yml`** references `Dockerfile.worker`, which does **not exist** in `backend/`.
- **`frontend/`** has **no GitHub Actions workflow** at all.

---

## 5. Source of Truth

| Concern | Authoritative Repository | Where Future Changes Go | Sync / Deployment Risk |
|---|---|---|---|
| **Backend API, Worker, Migrations** | `mmk31585/music-backend` (`backend/` submodule) | Directly in `music-backend`, then bump submodule pointer in `music` | High if devs run CI/Vercel from root repo instead of `music-backend` |
| **Frontend SPA & Capacitor Android** | `mmk31585/music-frontend` (`frontend/` submodule) | Directly in `music-frontend`, then bump submodule pointer in `music` | **Active drift right now:** local `frontend/` is **2 commits ahead of `origin/main`** (`aeb46ec`, `397751a`), and root repo points to a different commit (`+397751a`) |
| **ML Microservice** | `mmk31585/music` (`moja-ml-service/`) | Directly in parent repo `music` | Not independently versioned; coupled to parent umbrella repo |
| **Deployment / Compose Orchestration** | **Ambiguous / Fragmented** | Needs consolidation | 3 separate `docker-compose.yml` files + broken root `vercel.json` & missing `Dockerfile.worker` |

---

## 6. Architectural Unknowns & Risks

| # | Severity | Category | Finding / Unknown |
|---|---|---|---|
| 1 | **HIGH** | Git / Sync | `frontend/` submodule has 2 local unpushed commits (Capacitor Android) and is drifted from both `origin/main` and parent repo pointer. |
| 2 | **HIGH** | CI/CD | Root `.github/workflows/{ci,deploy,go}.yml` and root `vercel.json` do not match the current submodule layout (missing `submodules: recursive`, wrong `go.mod` path, missing `Dockerfile.worker`). |
| 3 | **HIGH** | Deployment | `backend/docker-compose.yml` references non-existent `Dockerfile.worker`. Unclear which Vercel project is actually connected to `music-three-coral.vercel.app` (root `music` vs `music-backend` vs custom root dir). |
| 4 | **MEDIUM** | Security Hygiene | `frontend/.env.android` and `frontend/.env.vercel` are committed to git; historical `.env` secret rotation noted in `STATE.md` is still pending. |
| 5 | **MEDIUM** | Runtime / Serverless | `frontend/src/plugins/client/client.ts` defaults axios timeout to `1500` ms; WebSockets fall back to 5s polling on `*.vercel.app`; `startPeriodicEnrichment` runs inside the API process (ineffective/duplicated on serverless or multi-replica). |
| 6 | **MEDIUM** | Toolchain Drift | `backend/go.mod` requires `go 1.27.4`, whereas root `Dockerfile`, `backend/Dockerfile`, and `AGENTS.md` specify `1.25.9` (and `.github/workflows/go.yml` specifies `1.20`). |
| 7 | **MEDIUM** | Data / API Duplication | Overlapping play-history tables (`listening_history` vs `play_history`), follow tables (3), WS endpoints (2), and Swagger missing ~130 routes. |
| 8 | **MEDIUM** | Unverified Cron | Root `vercel.json` schedules `/api/v1/cron/sync` daily, but no matching route registration was seen in `backend/internal/app/routes.go`. |
| 9 | **LOW** | Live Environment | Live production env vars (`STREAM_MODE`, `AUTH_PHONE_OTP_ENABLED`, `ML_SERVICE_BASE_URL`, OpenRouter keys, payment gateway status) cannot be verified from repo inspection alone. |
| 10 | **LOW** | Local Artifacts | Large compiled binaries (`backend/api` ~90 MB, `backend/worker` ~70 MB) sit inside `backend/`. |

---

## 7. Questions Requiring Human Confirmation

1. **Vercel Deployment Topology:** Which GitHub repo and Root Directory is deployed to `https://music-three-coral.vercel.app` (is it `mmk31585/music-backend` directly, or `mmk31585/music` with Root Directory set to `backend`)? Is `https://music-frontend-umber-delta.vercel.app` connected directly to `mmk31585/music-frontend`?
2. **Unpushed Frontend Commits:** Should the 2 local Android/Capacitor commits (`aeb46ec`, `397751a`) in `frontend/` be pushed to `music-frontend` and the submodule pointer updated in `music`, or are they experimental/local-only?
3. **ML Service Hosting & Status:** Is `moja-ml-service` deployed anywhere in production today, or is it local/VPS-only? Should it stay inside the parent repo or be extracted to its own repository?
4. **Background Worker & Cron:** In production, where does `cmd/worker` run (if at all — e.g., Fly.io/VPS alongside Vercel API)? Is `/api/v1/cron/sync` actually intended to exist?
5. **Tracked Frontend Env Files:** Do `frontend/.env.android` or `frontend/.env.vercel` contain any sensitive values, or only public `VITE_*` variables? Has the historical `.env` secret rotation from `backend/docs/agent/STATE.md` been completed?
6. **Go Version Target:** Is `go 1.27.4` in `backend/go.mod` intentional (meaning Dockerfiles and docs should align to it), or should CI/Docker pin a specific LTS release?
7. **Canonical Docker Compose:** Which `docker-compose.yml` is considered canonical for local full-stack development — root `docker-compose.yml` or `backend/docker-compose.yml`?
