# MUSE Final Code Review

Date: 2026-12-20. Independent review of all backend and frontend changes completed in this session.

## 1. Critical & High Findings Fixed
1. **Strict TypeScript Blindspot (`T-02`)** — `npm run typecheck` (`vue-tsc -p tsconfig.app.json --noEmit`) previously had **167 errors** (71 in non-test code + 38 in tests + broken `FEATURED_*` exports in `useAdminFeatured.ts` + runtime `ReferenceError` on `ListSessionsResponseSchema`).
   - **Fix:** Exported `FEATURED_*`, fixed all 71 non-test and 38 test TS errors cleanly, and verified `npm run typecheck` exits `0`.
2. **Admin Security & Data Integrity (`T-14`–`T-16`)**:
   - `moderation/routes.go`: `GET /moderation/reports/:id`, `POST /moderation/flag`, `GET /moderation/flags` lacked `modMW`; added `modMW` and nil-pointer guard in `ResolveReport`.
   - `permissions`: `SetRolePermissions` had broken `$%d` SQL placeholder for ≥2 permissions; `UpdateRole`/`DeleteRole` read `:id` instead of `:slug`; `ListRoles` omitted `permissions`. All fixed + cache invalidation added.
   - `analytics/repository.go`: duplicate `active_users_last_24h` column alias; fixed.
   - `cacheadmin/handler.go`: nil `h.rdb` panic guards added.
   - `catalog/routes.go`: `/artists/:artistID/albums` wired to `h.Album.Artists` instead of `h.Artist.Albums`; fixed.
   - `home/repository.go`: `UpdateFeatured` passed `"NOW()"` string literal instead of `time.Now().UTC()`; fixed.
   - `search/service_integration_test.go` & `service_test.go`: `svc.Search` missing 4th `type` arg breaking `go vet`; fixed.
3. **Frontend Contract & Runtime Fixes**:
   - `lyrics/routes.ts`: `useRequest` stripped `{ success, source, data }`; switched AI lyrics endpoints to `client.post`.
   - `useAdminTracks.ts` & `PageAdminTrackDetail.vue`: `clear_fields` → `cleared_fields` and `'synced'` → `'lrc'`.
   - `PageAdminGenres.vue` & `PageAdminVideos.vue`: fixed inverted `.trim!()` guards.
   - `PageAdminImportArtist.vue`: fixed 5 inverted boolean/non-null-assertion bugs.
   - `useTrackLike.ts`: resets singleton cache on logout and refetches on re-login.
   - `AdminAudioPreview.vue`: cleans up `Audio` and RAF/listeners on unmount.

## 2. Remaining Risks & Unverified Items
- **`realtime` Redis WS tests**: `internal/modules/realtime` tests hardcode Redis at `127.0.0.1:6379` DB 15 and fail in this network-isolated sandbox (`connection refused`). Must be run on a host with Redis running.
- **`contribution/repository.go` `ApplyToTarget`**: applying `lyrics`, `translated_lyrics`, `credits`, or `metadata` contributions targets columns not present in current `tracks`/`albums`/`artists` migrations (no destructive/unapproved migrations were added).
- **`tracks.published_at`**: migration 74 added `published_at` without `DEFAULT`; verify live DB rows before adding a backfill migration.
- **Uncommitted scratch/test artifacts**: `frontend/playwright-report/`, `frontend/test-results/`, and `frontend/tests/e2e/playback-queue.spec.ts` remain uncommitted.
