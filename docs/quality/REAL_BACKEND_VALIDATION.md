# Real Backend Validation (Cycle 2 — Phase E)

> Date: 2026-12-25  
> Scope: Disposable local PostgreSQL (`127.0.0.1:55432`, DB `muse_test`), Redis (`127.0.0.1:56379`), and Go backend (`backend/cmd/migrate` + `backend/cmd/api`). **No production systems or credentials were touched.**

## Infrastructure & Migrations

- `initdb -D /tmp/muse-test-infra/pgdata -U postgres --auth=trust --encoding=UTF8 --no-locale`: **Pass**
- `pg_ctl ... -o "-p 55432 -k /tmp/muse-test-infra/pgsock -h 127.0.0.1" start`: **Pass** (`CREATE DATABASE muse_test`)
- `redis-server --port 56379 ...` + `redis-cli -p 56379 ping`: **Pass (`PONG`)**
- `go run ./cmd/migrate`: **Pass (`goose: successfully migrated database to version: 83`, all 83 migrations applied)**
- `go build -o /tmp/muse-test-infra/muse-api ./cmd/api`: **Pass**

## Live HTTP Smoke Results (`http://127.0.0.1:18080`)

| Endpoint | Method | HTTP Status | Observed Response |
|---|---|---|---|
| `/api/v1/catalog/search?q=test` | `GET` | **200** | `success: true`, returned artist `"Test Artist"` |
| `/api/v1/browse/years` | `GET` | **200** | `decades[0].years` returned **`[2026,2025,2024]`** (integers — directly confirmed the real backend/frontend mismatch fixed in `BrowseDecadeItemSchema`) |
| `/api/v1/catalog/tracks/00000000-0000-0000-0000-000000000000` | `GET` | **404** | `{"error":"track not found"}` |
| `/api/v1/playlists` (unauthenticated) | `POST` | **401** | `{"success":false,"code":"UNAUTHORIZED","message":"authentication required"}` |
| `/api/v1/social/parties` | `GET` | **200** | `success: true`, returned active Listening Party payload (`هم‌شنوی · Ey Jan`, `status: "active"`) |
| `/health` & `/ready` (root paths) | `GET` | **404** | Mounted under a different prefix (not root `/health` or `/ready`) |

## Cleanup

All ephemeral processes (`muse-api`, `redis-server`, `postgres`) were stopped and `/tmp/muse-test-infra` was removed cleanly.

## Boundary Note

Multi-user dual-context playlist/party tests (`05-social-listening-party.spec.ts`) were run against the **mock backend**. Real end-to-end authenticated OTP, real Range `206` audio files on disk, and live WebSocket Listening Party fan-out across two browsers remain staging follow-ups.
