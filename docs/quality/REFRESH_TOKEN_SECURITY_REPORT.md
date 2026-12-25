# Refresh Token Security Report (Cycle 6)

> Finding closed: **`C5-FIND-001` — BY DESIGN & VERIFIED SECURE**

## Architecture (`backend/internal/modules/auth/service.go:228-314`, `internal/config/auth.go:206`)

MUSE uses **atomic PostgreSQL rotation (`RotateSession`) + bounded Redis grace window (`AUTH_REFRESH_REUSE_GRACE_SECONDS`, default `10s`, tested at `2s`) + full `token_family_id` revocation beyond grace**.

## Live Evidence (Redacted SHA-256 Prefixes Only)

| Scenario | Status | Evidence |
|---|---|---|
| Valid rotation `R0 -> R1` | **200** | `r0_hash: "51a955221a6e"`, `r1_hash: "4177f86ad5d5"`, `distinct: true` |
| Immediate reuse of `R0` within `2s` grace | **200** | `returned_hash: "4177f86ad5d5"`, **`matches_R1: true`** (returns cached persisted successor, never mints an unpersisted token) |
| Replay of `R1` after `2.5s` (> `2s` grace) | **401** | `replayStatus: 401`, **`successorAccessAfterRevoke: 401`** (entire token family revoked!) |
| Rate limiter on `/auth/refresh` | **429** | Engaged cleanly at 5/min (`successorRefreshAfterRevoke: 429`, `replayA: 429`) |
| Multi-session isolation (`Session A` logout vs `Session B`) | **200 / 401 / 200** | `logoutA: 200`, `meA_after: 401`, **`meB_after: 200`** |
