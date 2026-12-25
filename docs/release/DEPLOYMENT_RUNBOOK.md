# MUSE — Deployment Runbook

## Pre-Deploy Gate (Must Be Green)
1. Backend CI green (`go vet`, `go build`, `go test -race`, `gitleaks`, `trivy`).
2. Frontend CI green (`typecheck`, `lint`, `vitest run`, `build-only`).
3. Release tag/SHA recorded in release notes.
4. Confirm any new Goose migrations are **additive / backward-compatible** (never destructive on prod).

## Deploy Sequence (Staging First → Production)
1. **Migrations (if any):** Human runs `./scripts/migrate.sh status` then `./scripts/migrate.sh up` against **unpooled** `POSTGRES_URL_NON_POOLING`.
2. **Backend (`music-backend`):** Deploy via Vercel (`main` for prod, PR/staging branch for staging). Verify:
   - `curl -sf https://<api-host>/healthz` → `200`
   - `curl -sf https://<api-host>/api/v1/health/ready` → `200`
3. **Frontend (`music-frontend`):** Deploy via Vercel. Verify SPA loads with `0` console errors, `VITE_API_BASE_URL` points to matching backend env, and `/api/v1/health` proxy/rewrite returns `200`.
4. **Smoke Test (5 minutes):** Guest Home → OTP login → Persian Search → Play/Pause/Seek/Previous → Add to Playlist → Logout.
5. **Monitor (15 minutes):** Watch Sentry errors, HTTP 5xx rate, and API latency.

## Rollback Trigger & Action
If 5xx spike, auth outage, or broken playback occurs:
- Immediately promote the **previous healthy Vercel deployment** for frontend and/or backend (`Instant Rollback` in Vercel Dashboard).
- Do **not** run destructive `goose down` migrations unless explicitly approved after assessing data loss.
