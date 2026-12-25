# MUSE Quality Cycle 6 Plan

> Date: 2026-12-25  
> Goal: Verify refresh-token rotation security (`C5-FIND-001`), concurrency/atomicity, token-family revocation, cross-system Redis outage recovery, and S3-compatible HTTP contract.

## Ground Truth (`C5-FIND-001`)
- Inspected `backend/internal/modules/auth/service.go:228-314` and `internal/config/auth.go:206`.
- MUSE uses **atomic PostgreSQL rotation (`RotateSession`) + bounded Redis grace window (`AUTH_REFRESH_REUSE_GRACE_SECONDS`, default `10s`) + full `token_family_id` revocation beyond grace**.
- Cycle 6 proves all three properties live against real PostgreSQL + Redis with `AUTH_REFRESH_REUSE_GRACE_SECONDS=2` (logging ONLY SHA-256 token prefixes, never raw tokens).

## Environment Boundaries
- Live MinIO / AWS S3 server and physical Android/iOS devices are unavailable locally (`minio`/`mc`/`aws`/Docker/`adb`/`ios-deploy` absent).
- S3 driver contract is tested over real HTTP using AWS SDK v2 `NewS3Storage` + `httptest.Server`, while honestly marking live MinIO/S3 server validation as unverified.
