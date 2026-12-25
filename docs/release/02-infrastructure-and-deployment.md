# MUSE — Phase 5.2: Production Infrastructure & Deployment

> **Date:** 2026-12-25  
> **Safety Note:** No live production deploys, DNS changes, or service purchases were executed.

## 1. Environment Architecture

| Environment | Frontend | Backend API | Worker | DB / Redis | Storage | Auth / SMS |
|---|---|---|---|---|---|---|
| **Local Dev** | Vite `:3000` (proxy `/api/v1`) | Go `:8080` (`RUN_BACKGROUND_WORKERS=true`) | Optional container | Local Docker (`127.0.0.1:5432/6379`) | Local `uploads/` or MinIO | `SMS_PROVIDER=fake` |
| **Testing / CI** | Vitest + Playwright | `go test -race` | N/A | `miniredis` / CI service containers | Mock / temp dir | Fake SMS |
| **Staging** | Vercel Preview branch | Vercel Preview (`music-backend`) | Optional VPS/Fly | Neon staging branch + managed Redis | Staging S3 bucket (`STREAM_MODE=redirect`) | Kavenegar sandbox / test numbers |
| **Production** | Vercel (`music-frontend`, `main`) | Vercel (`music-backend`, `main`) | Dedicated Fly.io/VPS (`cmd/worker`) | Neon prod (pooled + unpooled URLs) + managed Redis | Prod S3 (`STREAM_MODE=redirect`) | Kavenegar prod (`AUTH_OTP_PEPPER >= 32B`) |

## 2. Containerization Review (Verified)
- **`backend/Dockerfile`:** Multi-stage, non-root `appuser`, aligned to `golang:1.27.4-alpine`, supports `CMD_DIR=api|worker` and `migrate` target.
- **`backend/docker-compose.yml`:** Fixed worker build to use `Dockerfile` (`CMD_DIR=worker`), bound Postgres/Redis ports to `127.0.0.1:`, fixed broken `redis-cli -a ping` healthcheck.
- **Root `docker-compose.yml`:** Canonical full-stack local dev (`postgres`, `redis`, `minio`, `migrate`, `backend`, `worker`, `frontend`, `ml`).
- **`moja-ml-service/Dockerfile`:** Non-root `appuser`, `python:3.12-slim` + pinned `uv:0.6.3`, `/api/v1/health/live` healthcheck.

## 3. CI/CD Workflows
- **`backend/.github/workflows/ci.yml`:** `go vet`, `golangci-lint`, `gitleaks`, `trivy`, Postgres 17 + Goose migrations, `go test -race`, 30% coverage gate.
- **`frontend/.github/workflows/ci.yml` *(new)*:** `npm ci`, `typecheck`, `lint`, `vitest run`, `build-only`.
- **Root `.github/workflows/go.yml` *(fixed)*:** Checks out submodules recursively, uses `backend/go.mod`, runs `go vet`/`go build`/`go test -race`.
- **Remaining CI note:** Root `.github/workflows/{ci,deploy}.yml` still assume flat root `go.mod` / `Dockerfile.worker` — disable or rewrite once Vercel-native deployment is confirmed.

## 4. Deployment & Rollback Reliability
- **Health endpoints:** `GET /healthz` (process liveness, no DB/Redis touch), `GET /api/v1/health`, `GET /api/v1/health/live`, `GET /api/v1/health/ready` (verifies Postgres + Redis).
- **Graceful shutdown:** `SIGINT`/`SIGTERM` handler cancels workers first, shuts down HTTP server with timeout, and calls `log.Sync()`.
- **Rollback:** Instant Vercel deployment promotion to prior immutable deployment; schema changes must remain backward-compatible (expand-and-contract) so app rollbacks never require destructive DB downs.
