# MUSE Quality Cycle 3 Plan

> Date: 2026-12-25  
> Goal: Deep integration validation against an isolated local stack (real Go API, PostgreSQL `muse_test` on `:55432`, Redis on `:56379`, local WAV storage in `/tmp/muse-cycle3/uploads`).

## Scope

1. Real authentication & OTP flow inspection (`POST /api/v1/auth/otp/*`).
2. Real playlist & library integration (plus race-detector Go tests).
3. Real media streaming (`200`, `206 Range`, `416`, `404`, `401` cover).
4. Realtime Listening Party transport discovery (`gorilla/websocket` over single-use Redis `GETDEL` tickets).
5. Database & concurrency validation (`go test -race -count=1`).
6. Failure recovery & clean ephemeral teardown.

## Safety Boundary

- Zero production access, zero real SMS, zero destructive migrations.
- Both `POSTGRES_URL` and `POSTGRES_URL_NON_POOLING` and `DATABASE_SOURCE` and `REDIS_URL` explicitly overridden to `127.0.0.1:55432/muse_test` and `127.0.0.1:56379`.
- Initial `SELECT count(*) FROM users;` verified `0` before seeding disposable Cycle 3 rows.
