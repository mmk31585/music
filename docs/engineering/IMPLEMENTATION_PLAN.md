# MUSE Implementation Plan

Priorities: **P0** blocks MVP/production · **P1** important · **P2** optional.
Status values are tracked in `PROGRESS.md`. A task is only COMPLETED when its acceptance criteria are met and VERIFIED when the listed checks pass.

## Phase 1 – Critical bugs & security

| ID | Pri | Problem / root cause | Solution | Files | Acceptance | Tests |
|---|---|---|---|---|---|---|
| T-01 | P0 | `FeaturedFormDialog` imports `FEATURED_*` constants never exported → `undefined` at runtime | Export constants; drop duplicate destructure | `composables/admin/useAdminFeatured.ts`, `components/admin/FeaturedFormDialog.vue` | No Rollup "not exported" warning; limits enforced in dialog | `npm run build`, `useAdminFeatured.test.ts` |
| T-02 | P0 | `typecheck` script checks nothing (root tsconfig has `files: []`) so 167 real type errors ship unseen | Point script at `tsconfig.app.json`; fix errors (non-test first, then tests) | `package.json`, `FeaturedList.vue`, `useAdminFeatured.ts`, `useUpload.ts`, `PageUpload.vue`, `utils/persian.ts`, … | `vue-tsc -p tsconfig.app.json --noEmit` = 0 errors and wired into `npm run build` | typecheck + vitest |
| T-03 | P0 | `pagehide` `sendBeacon` POSTs to a PUT/DELETE-only endpoint → presence never cleared | Use `fetch(..., {method:'DELETE', keepalive:true})` | `stores/player.ts` | Presence clears on tab close (manual/E2E) | store unit test |
| T-04 | P1 | `POST /devices` honours client `sessionId` | Always take session from auth context | `realtime/handler.go`, `dto.go` | Client-supplied value ignored | handler test |
| T-05 | P1 | Debug `console.log/debug` in production | Remove or gate on `import.meta.env.DEV` | 6 files | `rg console\.(log|debug)` clean in non-test src | lint |

## Phase 2 – Backend architecture & data integrity
| ID | Pri | Problem | Solution | Acceptance |
|---|---|---|---|---|
| T-06 | P1 | Tracks with `published_at IS NULL` invisible to discovery (migration 74, no default) | Verify in DB first; then add additive migration `DEFAULT now()` + backfill for `status='published'` | Count of published-but-invisible tracks = 0; migration reversible |
| T-07 | P1 | Playback-event pipeline: frontend client targets non-existent routes | Delete dead `usePlaybackEvents`/`playback-events` client, or align to `/events`; decide with product | No dead client code; `/events` documented |
| T-08 | P2 | `search` has no `genre` filter | Add `genre` param or remove UI affordance | contract documented |

## Phase 3/4 – Frontend state, playback & queue
| ID | Pri | Problem | Solution | Acceptance |
|---|---|---|---|---|
| T-09 | P1 | `queue-manager` (add/playNext/remove/reorder) has no unit tests | Add table-driven tests incl. current-index invariants | ≥ 90% of queue-manager branches covered |
| T-10 | P1 | `useTrackLike` singleton: stale after logout/login | Reset cache on auth change; test | like state correct after re-login |
| T-11 | P1 | `AdminAudioPreview` owns a stray `Audio` | Pause/dispose on unmount | no audio after navigation |

## Phase 5 – UI/UX (admin panel is the main gap)
| ID | Pri | Scope | Solution | Acceptance |
|---|---|---|---|---|
| T-12 | P0 | Admin shell: `LayoutAdmin`, `components/layouts/admin/*` | `dir="rtl"`, design tokens, frosted shell, mobile drawer, Persian nav | renders at 1440 and 390 px with no overflow |
| T-13 | P1 | Shared admin primitives (`AdminSectionHeader`, `AdminStatCard`, `AdminEmptyState`, `AdminDeleteConfirm`) | Migrate to tokens; fix `closable="deleting!"` bug and `v-model` mismatch | one consistent look |
| T-14 | P1 | Dashboard, Analytics, Cache | Persian RTL, tokens, responsive | per-page smoke test in browser |
| T-15 | P1 | Users, Moderation, Contributions, Permissions, Subscriptions, Settings | same | same |
| T-16 | P1 | Catalog: Tracks, Albums, Artists, Genres, Featured, Media, Videos, detail pages + form dialogs | same | same |
| T-17 | P1 | Ingestion, Ingestion Review, Import | same | same |
| T-18 | P2 | Remove ~12 orphaned legacy home components, `OTPStep.vue.bak`, fix `fa.json` `verify_and_continue`, `UsernameStep` typo | cleanup | build unchanged |

## Phase 8 – Automated testing
| ID | Pri | Scope |
|---|---|---|
| T-19 | P1 | Playwright smoke spec (public routes + admin redirect for guest) that runs without OTP |
| T-20 | P1 | Backend: add handler tests for admin RBAC (non-admin → 403, guest → 401) across `/admin/*` groups |

## Phase 9 – Production readiness
| ID | Pri | Item |
|---|---|---|
| T-21 | P0 | Run migrations on a throwaway DB, `docker compose config`, health endpoints, no secrets in git (`.env` untracked) |
| T-22 | P1 | Confirm CI runs `vue-tsc -p tsconfig.app.json`, vitest, `go vet`, `go test -race` |

Ordering: T-01…T-05 → T-02 → T-12/T-13 → T-14…T-17 → tests → T-21.
Out of scope (documented, not expanded): payments, social/rooms, gamification, ML service.
