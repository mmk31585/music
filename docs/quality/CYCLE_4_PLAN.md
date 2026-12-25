# MUSE Quality Cycle 4 Plan

> Date: 2026-12-25  
> Goal: Full real-backend 3-user product journey validation (Auth -> Collaborative Playlists -> Listening Party WebSockets -> Local Storage Contract -> Real Frontend-to-Backend Playwright E2E) + honest documentation of unavailable environments (MinIO/S3, physical Android/iOS).

## Current Verified Capabilities (from Cycles 1–3)
- Frontend: `Q-BUG-001`, `Q-BUG-002`, `Q-BUG-003` fixed; `vue-tsc` clean; 21/21 Vitest suites; 17/17 mock-backed Playwright quality tests.
- Backend: 83/83 Goose migrations on fresh PostgreSQL; Go race-detector green for `auth`, `auth/otp`, `playlist`, `realtime`, `social`; real local WAV `200`/`206`/`416`/`404`/`401` verified.

## Remaining Gaps Targeted in Cycle 4
1. Live 3-user OTP -> verify -> complete -> refresh rotation -> reuse rejection -> logout (`401`) against real Go API + PostgreSQL + Redis.
2. Live 3-user collaborative playlist lifecycle (owner, invited collaborator, non-member `403`, concurrent track adds, duplicate prevention, member removal, delete cleanup) verified in PostgreSQL.
3. Live 3-user Listening Party + real `gorilla/websocket` ticket/reconnect/latency checks.
4. Go storage adapter & player contract tests (`local` vs `s3` code paths).
5. Real frontend-to-backend Playwright E2E with zero API mocks.
6. Reproducible Android & iOS physical-device validation procedure.

## Unavailable Locally (Documented Honestly)
- `minio`, `mc`, `aws`, and Docker daemon are not available locally -> live S3/MinIO server validation cannot execute here.
- `adb` and `ios-deploy` / physical devices are not available locally -> physical-device playback checks remain unverified.

## Safety & Isolation Strategy
- Ephemeral PostgreSQL on `127.0.0.1:55432` (`muse_test`), Redis on `127.0.0.1:56379`, uploads in `/tmp/muse-cycle4/uploads`, Go API on `127.0.0.1:18080`.
- Explicit overrides for `POSTGRES_URL`, `POSTGRES_URL_NON_POOLING`, `DATABASE_SOURCE`, `REDIS_URL`, `REDIS_ADDR`.
- Dev OTP codes read strictly from `/tmp/muse-cycle4/api.log` (never exposed in HTTP JSON responses).
- Full teardown of processes and `/tmp/muse-cycle4` after execution.
