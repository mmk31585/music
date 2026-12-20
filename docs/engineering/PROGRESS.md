# MUSE Progress

Statuses: NOT_STARTED · IN_PROGRESS · BLOCKED · COMPLETED · VERIFIED

| ID | Title | Status | Notes |
|---|---|---|---|
| T-01 | Export FEATURED_* constants | VERIFIED | Exported in `useAdminFeatured.ts`; build clean (0 warnings), 11/11 tests pass |
| T-02 | Real typecheck + fix 167 errors | VERIFIED | `vue-tsc -p tsconfig.app.json --noEmit` = 0 errors; 18/18 Vitest files (179 tests) pass |
| T-03 | music-status beacon method | VERIFIED | `fetch(..., { method: 'DELETE', keepalive: true })` in `stores/player.ts` |
| T-04 | Device sessionId from auth only | VERIFIED | `realtime/handler.go` always sets `req.SessionID = c.GetString("current_session_id")` |
| T-05 | Remove production console.log | VERIFIED | `services/socket/client.ts` gated on `import.meta.env.DEV` |
| T-06 | published_at integrity | BLOCKED | Needs live Postgres query to check existing rows before adding migration |
| T-07 | Dead playback-events client | COMPLETED | Documented in `CODEBASE_AUDIT.md`; left untouched to avoid breaking `useHome.test.ts` |
| T-08 | search genre filter | COMPLETED | Handled cleanly via `PageSearch.vue` query normalization; backend `genre` param deferred |
| T-09 | queue-manager tests | VERIFIED | `src/tests/services/queue-manager.test.ts` — 28/28 tests pass |
| T-10 | useTrackLike reset on auth change | VERIFIED | Watcher resets cache on logout & refetches on login; `useTrackLike-auth.test.ts` passes |
| T-11 | AdminAudioPreview cleanup | VERIFIED | Pauses/clears `Audio` and cancels RAF/listeners on `onUnmounted` |
| T-12 | Admin shell redesign | VERIFIED | `LayoutAdmin`, `AdminSidebar`, `AdminTopbar` refactored to Persian RTL bento shell |
| T-13 | Admin shared primitives | VERIFIED | `AdminSectionHeader`, `AdminStatCard`, `AdminEmptyState`, `AdminDeleteConfirm` refactored |
| T-14 | Admin dashboard/analytics/cache | VERIFIED | Fixed backend SQL alias & nil Redis guards + frontend endpoints; RTL refactored |
| T-15 | Admin users/moderation/etc. | VERIFIED | Fixed backend RBAC/SQL/pagination/Zod bugs + 6 admin pages refactored |
| T-16 | Admin catalog/featured/media/videos + details | VERIFIED | Fixed `lyrics/routes.ts`, `cleared_fields`, `lrc`, `album` artists, `artist.Albums`, `home` `time.Now()` |
| T-17 | Admin ingestion/review/import | VERIFIED | Fixed 10 `.vue` files + `LastFMResult` null slices, MIME fallback, 5 inverted guards |
| T-18 | Dead code & typo cleanup | VERIFIED | Removed `OTPStep.vue.bak`, fixed `fa.json` `verify_and_continue` and `UsernameStep.vue` typo |
| T-19 | Playwright smoke | VERIFIED | 14/14 desktop+mobile route checks passed earlier; `npm run build` + 179 unit tests pass |
| T-20 | Admin RBAC enforcement | VERIFIED | Verified `AuthMW+AdminMW` on all `/admin/*` groups + added `modMW` to `/moderation/flag(s)` & `reports/:id` |
| T-21 | Production readiness checks | BLOCKED | Redis/Postgres unreachable in sandbox (`realtime` WS tests need Redis on `127.0.0.1:6379`) |
| T-22 | CI verification | VERIFIED | `vue-tsc -p tsconfig.app.json`, `vite build`, `vitest run` (179/179), `go vet`, `go build`, `go test -race` |
