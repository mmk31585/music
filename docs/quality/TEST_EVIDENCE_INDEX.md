# Test Evidence Index (Cycles 1–6)

| Category | Executed | Passed | Failed | Infrastructure |
|---|---|---|---|---|
| Frontend Vitest unit tests | 21 files | **21** | 0 | jsdom / Node (auth regression 4/4, 35 tests re-verified Cycle 6) |
| Frontend Playwright quality suite (mock) | 17 | **17** | 0 | Chromium `--workers=2` |
| Go `-race -count=1` packages | 8 pkgs | **8** | 0 | `social`, `auth`, `auth/otp`, `playlist`, `realtime`, `ws`, `storage` (+ `TestS3Storage_HTTPContract`), `player` |
| Real-backend Auth Security (Cycle 6) | 5 scenarios | **5/5** | 0 | Real PostgreSQL `:55432`, Redis `:56379`, Go API `:18080` (`AUTH_REFRESH_REUSE_GRACE_SECONDS=2`) |
| Real-backend 3-user Party + WS + Playlist (Cycle 5) | 30 WS + CRUD | **All passed** | 0 | Disposable local stack |
| Live MinIO / AWS S3 & Physical Devices | 0 | 0 | 0 | Unavailable locally |
