# MUSE — Rollback Plan

## 1. Frontend Rollback (`music-frontend` on Vercel)
1. Open Vercel Dashboard → `music-frontend` → **Deployments**.
2. Select the last known healthy Production deployment → **Promote to Production** (*Instant Rollback*, ~seconds).
3. Hard-refresh SPA and verify Workbox SW updates cleanly with 0 console errors.

## 2. Backend Rollback (`music-backend` on Vercel)
1. Open Vercel Dashboard → `music-backend` → **Deployments**.
2. Select the last known healthy Production deployment → **Promote to Production**.
3. Verify `GET /healthz` and `GET /api/v1/health/ready` return `200`.

## 3. Database Migration Rollback Policy
- Prefer **forward fixes** over `goose down` on production.
- All Beta migrations follow expand-and-contract so older API deployments continue working during an app rollback.
- Only run `down` or restore a Neon branch after explicit human sign-off.
