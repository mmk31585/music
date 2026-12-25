# MUSE — Self-Review, Decisions & Phase 3 Readiness Packet

> **Date:** 2026-12-25  
> **Purpose:** Self-review of all Phase 1 (`docs/audit/`) and Phase 2 (`docs/product-strategy/`) deliverables, resolving every open question with either a **verified fact** or an **explicit recommended default decision**, so Phase 3 implementation can begin cleanly with zero ambiguity.  
> **Safety Note:** No source code was modified. Only **key names** (never values) of `frontend/.env.android` and `frontend/.env.vercel` were inspected.

---

## 1. Self-Review of Phase 1 & Phase 2 Deliverables

- **Completeness:** 12 structured documents delivered across `docs/audit/` (7 files) and `docs/product-strategy/` (5 files).
- **Consistency Check:** Issue IDs (`MUSE-01`–`MUSE-18`), requirement IDs (`FR-01`–`FR-10`), personas (`S1`–`S5`), and priorities (`P0`/`P1`/`P2`/`Not Now`) align cleanly across all docs.
- **Refinement Found During Self-Review (Upgrading Accuracy):**
  - Previously, `frontend/.env.android` and `frontend/.env.vercel` were flagged as *possible* secret-leak risks because they are tracked in Git. **Verified key-only check on 2026-12-25:**
    - `frontend/.env.android`: contains **only** `VITE_API_BASE_URL` (public).
    - `frontend/.env.vercel`: contains **only** `VITE_API_BASE_URL`, `VITE_API_URL`, `VITE_APP_NAME`, `VITE_APP_ENV`, `VITE_STORE_TYPE`, `VITE_CORS_ALLOWED_ORIGINS` (all public `VITE_*` variables).
    - **Updated Risk:** **LOW** (hygiene only — no secrets present in those two files). However, the **historical backend `.env` secret rotation** noted in `backend/docs/agent/STATE.md` **remains a real human-only security task**.
- **Known Limitations Honestly Preserved:** Live browser Lighthouse/CWV, Neon `EXPLAIN ANALYZE`, real user interviews, and live Vercel dashboard settings cannot be accessed inside this offline sandbox and remain flagged for Phase 3/Closed Beta verification.

---

## 2. All 14 Open Questions Answered (Verified Facts + Recommended Defaults)

### 2.1 Technical & Infrastructure Questions (`01-project-discovery.md` §7)

| # | Question | Status / Answer | Action / Owner |
|---|---|---|---|
| T1 | **Vercel Deployment Topology** (`music-three-coral.vercel.app` & frontend) | **Verified from config:** `frontend/vercel.json` builds Vite SPA (`dist/`) and rewrites `/api/(.*)` → `https://music-three-coral.vercel.app/api/$1`. Root `vercel.json` expects `./cmd/api` at root (which does not exist — it lives at `backend/cmd/api`). **Recommended Default:** Deploy `music-backend` repo directly for the API and `music-frontend` repo directly for the SPA; remove or fix stale root `vercel.json`. | Human confirms Vercel dashboard link |
| T2 | **Unpushed `frontend/` Android Commits** (`aeb46ec`, `397751a`) | **Recommended Default:** Do **not** discard them — push them to a feature branch (e.g., `feat/capacitor-android`) on `music-frontend`, keep `main` focused on Web/PWA Closed Beta, and disable `cleartext`/`allowMixedContent` before any release APK build. | Push / branch in Phase 3 prep |
| T3 | **ML Service Hosting & Repo Strategy** | **Verified:** `moja-ml-service/` is tracked inside parent `music` repo; `STATE.md` reports local `.venv` corrupted. **Recommended Default:** Keep `moja-ml-service/` in the parent repo for now (avoid repo-split churn during Beta) and treat ML lyrics/covers as **optional non-blocking enhancements** in Closed Beta. | Defer extraction to post-Beta |
| T4 | **Background Worker & `/api/v1/cron/sync`** | **Verified:** Zero `cron` routes exist in `backend/internal/`. `startPeriodicEnrichment` runs inside `RegisterRoutes` (wrong for serverless). **Recommended Default:** **Remove** the dead `crons` entry from root `vercel.json` and move periodic enrichment into `WorkerContainer` (`cmd/worker`). Run `cmd/worker` on Fly.io/VPS only when needed for imports/analytics. | DevOps / Backend (Phase 3) |
| T5 | **Tracked `frontend/.env.*` & Secret Rotation** | **Verified (keys only):** `frontend/.env.android` and `frontend/.env.vercel` contain **only public `VITE_*` keys** (no server secrets). **Still Required:** Complete rotation of historical backend `.env` secrets noted in `backend/docs/agent/STATE.md` (JWT, DB, etc.). | **Human-Only** (rotate prod secrets) |
| T6 | **Go Version Target** | **Verified:** `backend/go.mod` requires **`go 1.27.4`**, while Dockerfiles/docs say `1.25.9` and `.github/workflows/go.yml` says `1.20`. **Recommended Default:** Treat **`backend/go.mod` (`1.27.4`) as authoritative**; align Dockerfiles, CI workflows, and `AGENTS.md` to it (and delete stale `.github/workflows/go.yml`). | Backend / DevOps (Phase 3) |
| T7 | **Canonical `docker-compose.yml`** | **Verified:** Root `docker-compose.yml` covers the full stack (`postgres`, `redis`, `minio`, `migrate`, `backend`, `worker`, `frontend`, `ml`), while `backend/docker-compose.yml` references a missing `Dockerfile.worker`. **Recommended Default:** Use **root `docker-compose.yml`** as canonical full-stack local dev; fix `backend/docker-compose.yml` to use `Dockerfile` with `ARG CMD_DIR=worker` (and bind dev ports to `127.0.0.1:`). | DevOps (Phase 3) |

### 2.2 Product Owner Questions (`04-muse-mvp-prd.md` §8)

| # | Question | Recommended Default Decision (Unblocks Phase 3) |
|---|---|---|
| P1 | **Content Licensing & Ownership Policy** | Closed Beta remains **strictly invite-gated user-owned/curated uploads only** (consistent with `AGENTS.md`). Add a clear uploader attestation checkbox ("I own or have rights to upload this audio") before public launch. |
| P2 | **Geographic Availability (`+98` vs Diaspora)** | Closed Beta targets **Iranian `+98` mobile numbers** via Kavenegar OTP (matches implemented `internal/common/phone`). Defer international SMS/email auth until post-Beta demand is confirmed. |
| P3 | **Free vs. Premium Entitlements** | **100% free** during Closed Beta — no paywalls or tier gating — to maximize core listening & retention signal. |
| P4 | **Offline Playback Rights** | **Deferred (`P2`)** until Public Web Launch is stable and content-rights rules for cached audio are finalized. |
| P5 | **Native Android Timing** | **Defer store release** until Web/PWA Closed Beta passes P0/P1 gates; park existing Capacitor work on a branch. |
| P6 | **Monetization Direction** | **Confirmed Out of Scope** for Closed Beta (IDPay/Zarinpal remain dormant until retention & D30 cohort data exist). |
| P7 | **Deployment Topology & Cron** | Same as T1 & T4 above: `music-backend` + `music-frontend` directly on Vercel, remove dead `/api/v1/cron/sync`. |

---

## 3. Human-Only Action Checklist (Cannot Be Done by Agent)

1. Rotate any historical secrets from old git history (JWT secrets, Neon DB password, storage/Kavenegar keys) in production dashboards.
2. Confirm in Vercel Dashboard which repo/branch/root-directory deploys `music-three-coral.vercel.app` and `music-frontend-umber-delta.vercel.app`, and confirm `STREAM_MODE=redirect` and `VITE_API_TIMEOUT_MS=30000`.
3. Approve pushing the 2 local Android commits (`aeb46ec`, `397751a`) to a branch (not directly to `main`).
4. Provide explicit go-ahead to begin **Phase 3 (Sprint 1: P0 Fixes)**.

---

## 4. Phase 3 — Ready-to-Execute Sprint 1 Backlog (Disjoint Parallel Tracks)

### Track A — Backend (`music-backend`)
1. **`MUSE-01` (Critical):** Fix `upload.Service.CreateDraft` (`internal/modules/upload/service.go`) — UUID PK + single DB tx (`SELECT ... FOR UPDATE`) + race test.
2. **`MUSE-02` (Critical):** Fix `RateLimitIP` / `RateLimitOptional` (`internal/common/middleware/ratelimit.go`) — atomic Redis Lua script + safe fail behavior + concurrency test.
3. **`MUSE-11` (High):** Delete dead `player.RegisterPrivateRoutes` (`internal/modules/player/routes.go`).
4. **`MUSE-09` (High):** Move `startPeriodicEnrichment` out of `RegisterRoutes` into `WorkerContainer`; add `STREAM_MODE=redirect` branch to `StreamAdminTrack`.
5. **`MUSE-05` (High):** Restrict `?token=` JWT query param strictly to streaming routes (`internal/modules/auth/middleware.go`).
6. **Cleanup:** Remove dead passwordless `auth.Service.Login`, remove duplicate RequestID/body-limit middlewares (`cmd/api/main.go`), align `backend/Dockerfile` to `go 1.27.4`, fix `backend/docker-compose.yml` worker build.

### Track B — Frontend (`music-frontend`)
1. **`MUSE-03` (Critical):** Fix `request-factory.ts:116-129` so standard HTTP `403` does **not** clear auth state or redirect to login.
2. **`MUSE-08` (High):** Raise default Axios timeout (`plugins/client/client.ts:4`) from `1500` ms to `30000` ms.
3. **`MUSE-10` (High):** Cache `getMyAccess()` in `auth-guard.ts` and replace catch-all login redirect with inline retry error.
4. **`MUSE-13` (Medium):** Fix `hasPrevious` at `0:00` (`stores/player.ts`), fix `play(src)` restart (`audio-engine.ts`), fix `otpSecondsRemaining` reactivity (`stores/user-auth.ts`).
5. **`MUSE-08` (High):** Split the `1.7 MB` `index-*.js` bundle with acyclic `manualChunks` & lazy loading; move `@playwright/test` to `devDependencies`.
6. **CI:** Add `frontend/.github/workflows/ci.yml` (`typecheck`, `lint`, `test:unit:run`, `build-only`).

### Track C — Root Repo (`music`)
1. Fix/remove broken root `.github/workflows/{ci,deploy,go}.yml` and stale `/api/v1/cron/sync` in `vercel.json`.
2. Update stale root `README.md` to match actual submodule layout.
3. Bump `backend` and `frontend` submodule pointers **after** Tracks A & B merge.

---

**Everything in Phase 1 & Phase 2 is now reviewed, reconciled, and ready for Phase 3 execution on your go-ahead.**
