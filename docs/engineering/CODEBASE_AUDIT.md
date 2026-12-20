# MUSE Codebase Audit

Date: 2026-12-20. Method: static inspection + commands actually executed in this environment.
Legend: **[C]** confirmed by reading code or running a command · **[R]** risk, not reproduced · **[U]** unverified (could not run here).

## 1. Existing architecture

Monorepo with two git repositories (`backend/`, `frontend/` are separate repos tracked as submodule-style pointers from the root).

- **Backend** – Go modular monolith (`module music`, Gin). `cmd/api`, `cmd/worker`, `cmd/migrate`. Manual DI in `internal/app/container.go`; all routes registered once in `internal/app/routes.go`. ~72k LOC (non-test), 81 test files.
- **Frontend** – Vue 3 + TypeScript + Vite 7 + Pinia + PrimeVue 4 + Tailwind v4, vue-i18n (fa default, RTL-first). 246 `.vue` files, 19 unit-test files, 3 Playwright specs.
- **Infra** – Postgres 17 (pgx/sqlx, Goose migrations), Redis/Valkey (rate limit, tickets, completion tokens), local or S3 storage, optional Python ML service. GitHub workflows present (`ci.yml`, `deploy.yml`, `go.yml`) **[U: contents not audited]**.

## 2. Actual stack
Gin 1.12, golang-jwt v5, zap, goose, gorilla/websocket, swaggo. Vue Router 4, Pinia 3, axios + custom `request-factory`, zod 4, vitest 4, Playwright.

## 3. Backend modules (`internal/modules`)
ai, analytics, auth(+otp), cacheadmin, catalog(artist/album/genre/track/stats), contribution, covers, creator, dashboard, features, follow, gamification, health, history, home, importcmd, ingestion, library, lyrics, media, moderation, notification, permissions, player, playlist, public, queue, reactions, realtime, recommendation, reputation, search, social, subscription, upload, video. Admin routes are mounted per module under `/admin/*` with `AuthMW + AdminMW` (`RequireRoleHierarchical`) **[C]**.

## 4. Frontend architecture
- **Playback authority**: exactly one playback `Audio` element (`services/player/audio-engine.ts`), driven by `player-engine.ts`, owned by `stores/player.ts` **[C]**. Other `new Audio()` uses: `preload-manager.ts` (preload only) and `components/admin/AdminAudioPreview.vue` (admin preview).
- **Queue**: `services/player/queue-manager.ts` (`addToQueue`, `playNext`, `reorderQueue`) exposed through the store **[C]**.
- **Likes**: singleton cache in `composables/player/useTrackLike.ts` shared by all callers **[C]**.
- **Home**: `composables/home/useHome.ts` + `stores/home.ts` (module-scope request state).

## 5. Use-case status (13)
| # | Use case | Status | Evidence |
|---|---|---|---|
| 1 | Authentication (phone+OTP, sessions, logout) | Implemented, hardened | OTP flow + limiter + revocation; `useAuth`, sessions UI |
| 2 | Home discovery | Implemented | new-releases/popular/featured/recently-played endpoints live (curl 200) |
| 3 | Search | Implemented | `/catalog/search` 200; no `genre` filter server-side **[C]** |
| 4 | Playback | Implemented | single engine; audio-quality selector had no backend support and was removed |
| 5 | Queue | Implemented | add/playNext/remove/reorder exist; E2E coverage is a scratch spec only |
| 6 | Library (like/history) | Implemented | `/library/*`, `/history/*` |
| 7 | Track details | Implemented | `PageTrack.vue` rebuilt |
| 8 | Reliability & security | Partial | see §7 |
| 9 | Playlists | Implemented | CRUD + add track |
| 10 | Synced lyrics | Implemented | `/tracks/:id/lyrics` |
| 11 | Profile | Implemented | customization persisted in `preferences` JSON |
| 12 | Upload/content mgmt | Implemented (admin) | ingestion pipeline; admin UI not RTL/consistent (§9) |
| 13 | Playback prefs | Implemented | shuffle/repeat sync'd with engine |

## 6. Confirmed problems
1. **[C] Silent typecheck gap** – `npm run typecheck` runs `vue-tsc --noEmit` against the solution `tsconfig.json` (`"files": []`), so it checks nothing. `vue-tsc -p tsconfig.app.json --noEmit` reports **167 errors** (53 in `FeaturedList.vue`, 15 in `useAdminFeatured.ts`, 13 each in `useUpload.test.ts`/`useCrossTabAuth.test.ts`, …).
2. **[C] Broken imports** – `FeaturedFormDialog.vue` imported `FEATURED_*` constants that `useAdminFeatured.ts` did not export (build warning; values were `undefined`). Fixed in this pass.
3. **[C] Admin panel not on the design system** – 0 of the admin files declare `dir="rtl"`; 38 admin files still use legacy tokens (`spotify`, `aurora`, `text-slate`, `min-h-screen`, `pb-32/36`).
4. **[C] Dead/orphaned code** – ~12 legacy components in `pages/app/home/` unreferenced; `usePlaybackEvents` + `services/api/playback-events` unused and target routes the backend doesn't have; `QuickActionsGrid` links to nonexistent `/radio`.
5. **[C] `pagehide` beacon uses POST** for `/users/me/music-status`; backend only accepts PUT/DELETE.
6. **[C] 12 `console.log/debug` calls** in production sources (`player-engine.ts` ×5, `useAdminTracks.ts` ×3, others).
7. **[C] Main bundle 1.6 MB** (459 kB gzip) – single vendor chunk by design (earlier manualChunks caused TDZ cycles).
8. **[C] Test gaps** – no unit tests for admin pages/composables other than `useAdminFeatured`; no frontend tests for queue-manager, audio-engine, search, library; E2E consists of auth + a scratch playback spec.

## 7. Security observations
- **[C] Fixed earlier**: `POST /events` lacked optional auth (always anonymous); device registration 500 (NULL session); "log out current device" revoked all sessions.
- **[C]** Admin endpoints are all behind `AuthMW+AdminMW`; frontend guard additionally checks role (`requiresRole: 'admin'`).
- **[R]** `realtime` `POST /devices` accepts a client-supplied `sessionId` when present (defaults from auth context). Should always derive from the authenticated session.
- **[R]** `auth.Logout` accepts an `accessToken` in the body in addition to the Bearer header.
- **[R]** Upload validation (type/size/magic bytes) not re-audited in this pass.
- **[U]** Rate-limit behaviour with Redis down (fail-open vs fail-closed) not exercised.

## 8. Performance
- 1.6 MB entry chunk; PWA precache 4.1 MB.
- **[R]** `featured`/`new-releases` queries rely on `published_at`; migration 74 added the column with no default, so tracks inserted without it are invisible to discovery. Needs a data check, not a guess.

## 9. UI/UX
Consumer pages (auth, onboarding, home, search, library, profile, settings, track, artist, player) were rebuilt on the Persian-RTL frosted design system in earlier passes and verified at 1440×900 and 390×844 (0 console errors / overflow on 7 routes). **Admin panel (≈11.4k LOC across 21 pages + 20 components) was not touched and is visually and linguistically inconsistent** – see `UX_AUDIT.md`.

## 10. Testing status (executed today)
- Frontend `vitest run`: **16 files / 150 tests passed**.
- Backend `go test ./... -count=1`: all runnable packages **pass**; `internal/modules/realtime` **fails here** because its tests hardcode Redis at `127.0.0.1:6379`, which this sandbox cannot reach **[U on a machine with Redis]**.
- `go vet ./...`, `go build ./cmd/api ./cmd/worker`, `npm run build`: pass (last run).

## 11. Technical debt
Strict-mode TS errors (167), legacy home components, duplicate auth views removed earlier, `.bak` files (`OTPStep.vue.bak`), swagger regenerated but not verified against handlers, `UsernameStep.vue` typo, `auth.verify_and_continue` locale string corrupted (`تأیید و continuation`).

## 12. Recommended improvements
See `IMPLEMENTATION_PLAN.md`.
