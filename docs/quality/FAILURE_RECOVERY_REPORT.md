# Failure & Recovery Report (Cycle 3)

## Verified Failure Handling

| Scenario | Layer | Result | Evidence |
|---|---|---|---|
| Out-of-bounds media Range (`bytes=999999-1000000`) | Real Go API | **PASS (`416`)** | `range_416: {"status":416}` |
| Missing track metadata | Real Go API | **PASS (`404`)** | `missing_track: {"status":404}` |
| Unauthenticated cover access | Real Go API | **PASS (`401`)** | `unauth_cover: {"status":401}` |
| Invalid frontend route | Chromium E2E | **PASS** | `07-adversarial-perf.spec.ts` (`consoleErrors=0`) |
| Non-admin hitting `/admin/users` | Chromium E2E | **PASS** | Redirected cleanly to `/auth?redirect=/admin/users` |
| Vite `Outdated Optimize Dep` / chunk error | Frontend Router | **PASS** | `router.onError` single-reload guard + `optimizeDeps.include` |
| Backend health endpoint | Real Go API | **PASS (`200`)** | `GET /api/v1/health` -> `{"status":"ok"}` |
