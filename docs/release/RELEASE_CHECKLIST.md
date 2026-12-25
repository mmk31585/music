# MUSE — Beta Release Checklist

## Code & Automated Tests (Verified in Workspace)
- [x] `backend`: `go vet ./...`, `go build ./...`, `go test ./... -race -count=1` green (incl. `realtime` on `miniredis`)
- [x] `frontend`: `npm run typecheck` (0 errors), `npx vitest run` green, `npm run build-only` green
- [x] Critical bugs fixed: `MUSE-01`, `MUSE-02`, `MUSE-03`, `MUSE-05`, `MUSE-09`, `MUSE-10`, `MUSE-11`, `MUSE-13`, `SEC-09`, `permissions` panic fix
- [x] `frontend/.github/workflows/ci.yml` added; `.github/workflows/go.yml` fixed; Go `1.27.4` aligned

## Human, Staging & Operational Gates (Pending Live Execution)
- [ ] **RB-01:** Historical backend `.env` secrets rotated in prod/staging dashboards
- [ ] **RB-02:** Changes committed on clean branches and submodule pointers synced
- [ ] **RB-03:** Vercel projects confirmed (`music-backend` + `music-frontend`); `STREAM_MODE=redirect`, `VITE_API_TIMEOUT_MS=30000`, exact `CORS_ALLOWED_ORIGINS` set
- [ ] **RB-04a:** Live Staging `/api/v1/health/ready` returns `200` (Postgres + Redis healthy)
- [ ] **RB-04b:** Real Staging smoke test: Phone+OTP → Home → Persian Search → Play/Pause/Seek/Prev → Queue → Playlist → Logout
- [ ] **RB-04c:** Neon Postgres backup/restore verified on a non-production branch
- [ ] **RB-04d:** Sentry receives a synthetic test error on Staging (no tokens/PII attached)
- [ ] **RB-04e:** Rollback test executed on Staging (revert Vercel deployment to previous build)
