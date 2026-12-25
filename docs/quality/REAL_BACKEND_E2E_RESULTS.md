# Real Backend E2E Results (Cycle 3)

> Date: 2026-12-25  
> Separate from mock-backed Playwright suites (`tests/e2e/quality/`).

## Real Backend Execution (`cycle3-real-integration.mjs`)

- **Database:** Isolated ephemeral PostgreSQL (`127.0.0.1:55432`, `muse_test`, `0` initial users, `83` migrations, `1` artist + `1` album + `2` tracks seeded)
- **Redis:** Isolated ephemeral Redis (`127.0.0.1:56379`)
- **Storage:** Local WAV (`48,044` bytes) at `/tmp/muse-cycle3/uploads/tracks/cycle3-test.wav`
- **Results:**
  - `GET /api/v1/health`: **200** `{"status":"ok"}`
  - `GET /api/v1/player/tracks/:id`: **200** `"Cycle3 Track One"`
  - `GET /api/v1/player/tracks/:id/stream` (full): **200**, `audio/wav`, `accept-ranges: bytes`, `48044` bytes, `RIFF` header
  - `GET /api/v1/player/tracks/:id/stream` (`Range: bytes=0-1023`): **206**, `bytes 0-1023/48044`, `1024` bytes, `RIFF` header
  - `GET /api/v1/player/tracks/:id/stream` (`Range: bytes=999999-1000000`): **416**
  - `GET /api/v1/player/tracks/00000000-...`: **404**
  - `GET /api/v1/player/tracks/:id/cover` (unauth): **401**
  - `POST /api/v1/auth/otp/request` (×3 users): **200** (`{ requestId, expiresIn, resendAfter }`, code securely logged only in dev log, never in HTTP JSON)

## Mock-Backed Playwright Suites (Unchanged Reference)

- `tests/e2e/quality/`: **17 / 17 passed** (`--workers=2`), `vue-tsc` **0 errors**, Vitest **21 / 21 files**, `vite build` **clean**.
