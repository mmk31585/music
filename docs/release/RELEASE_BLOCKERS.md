# MUSE — Release Blockers (Closed Beta)

| ID | Severity | Blocker | Owner | Blocks Beta? | Unblock Criteria |
|---|---|---|---|---|---|
| **RB-01** | **Critical** | Historical backend `.env` secrets in Git history (`MUSE-06`) | **Human** | **YES** | Rotate JWT secrets, DB password, storage/SMS keys in production dashboards |
| **RB-02** | **High** | Uncommitted Phase 4 working trees & unpushed `frontend/` Android commits (`aeb46ec`, `397751a`) | **Human / Eng** | **YES** | Commit changes on clean branches in `music-backend`, `music-frontend`, `music`; park Android commits on feature branch |
| **RB-03** | **High** | Production Vercel topology & env vars unverified (`STREAM_MODE=redirect`, `VITE_API_TIMEOUT_MS=30000`, `CORS_ALLOWED_ORIGINS`) | **Human** | **YES** | Confirm in Vercel Dashboard + hit `/api/v1/health/ready` returning `200` |
| **RB-04** | **High** | Live Staging QA & Neon backup/restore drill not yet executed | **QA / SRE** | **YES** | Run core journeys on Staging (real OTP, play/seek/pause/prev, playlist CRUD) + verify Neon PITR/backup restore on non-prod DB |
| **RB-05** | Medium | `HttpOnly` refresh cookie migration (`MUSE-04`) | Eng | No (post-Beta P1) | Complete before Public Web Launch |
| **RB-06** | Medium | `main` JS bundle still `1.2 MB` (`342.92 kB` gzip) | Eng | No (monitor LCP) | Measure real mobile 4G LCP in Staging; lazy-load heavy admin/player modules |
| **RB-07** | Medium | `Play History` / `Follow` schema duplication (`MUSE-12`) | Eng | No | Consolidate in post-Beta migration |
