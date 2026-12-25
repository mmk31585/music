# Regression Test Results (Cycle 2)

> Date: 2026-12-25

## Playwright Quality Suite (Real Local Chromium, `--workers=2`)

| Suite | Result | Key Evidence |
|---|---|---|
| `01-onboarding-auth.spec.ts` | **3 / 3 Pass** | Guest Home (`consoleErrors=0`), `/auth` phone input, reload session persistence |
| `02-discovery-search.spec.ts` | **2 / 2 Pass** | **`Q-BUG-001` fixed** (`شجریان`, `Valiasr`, `شب تهران`, `xyznonexistentquery123` + reload) & `/track`, `/artist`, `/album` |
| `03-player-playback.spec.ts` | **2 / 2 Pass** | `HTTP 206` Range (`bytes 0-1023/48044`) & **`Q-BUG-003` fixed** (`track->search consoleErrors=0 errors=[]`) |
| `04-library-playlists.spec.ts` | **1 / 1 Pass** | Library & playlist detail (`failedApi=0`) |
| `05-social-listening-party.spec.ts` | **2 / 2 Pass** | Mock-backed dual context + concurrent test (`ownerAdd=201 dupAdd=409 nonOwnerAdd=403`) |
| `06-visual-a11y-responsive.spec.ts` | **5 / 5 Pass** | **`Q-BUG-002` fixed** (`accent="#2dd4bf"`, `0px` overflow, `dir="rtl"` on all 5 viewports) |
| `07-adversarial-perf.spec.ts` | **2 / 2 Pass** | `404` route & `/admin/users` redirect to `/auth?redirect=/admin/users` |
| **Total** | **17 / 17 Pass** | |

## Frontend Unit Tests, Typecheck & Build

- **`vue-tsc --noEmit -p tsconfig.app.json`:** Pass (0 errors)
- **`npx vitest run`:** **21 / 21 test files passed** (`193` tests in full run + `1` test in `useTheme.test.ts` after `matchMedia` stub)
- **`npm run build-only`:** Pass (see `QUALITY_CYCLE_2.md`)

## Backend Migrations & Live Smoke

- **Goose Migrations (`cmd/migrate`):** **83 / 83** applied cleanly to fresh PostgreSQL `muse_test`
- **Live Go API HTTP Checks:** Search `200`, Browse Years `200`, Missing Track `404`, Unauth Playlist `401`, Listening Parties `200`
