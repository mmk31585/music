# MUSE — Next Refactor Plan (Post-Phase 4)

> **Date:** 2026-12-25  
> **Already Cleaned in This Pass:**  
> - Deleted dead `backend/internal/modules/player/stream.go` (0 external callers).  
> - Deleted 3 orphaned frontend pages (`PagePlaylists.vue`, `PageRecentlyPlayed.vue`, `PageBrowse.vue` — 0 refs in `src/` & `tests/`).  
> - Added `frontend/DESIGN.md` & updated root `AGENTS.md` (`go 1.27.4`, Phase 1–4 docs map, verified invariants).

## Tier 1 — High-Impact Reliability & Security Refactors (Do Next)

| # | Repo | Scope | Goal | Risk |
|---|---|---|---|---|
| 1 | Backend | `internal/modules/upload/` | Wrap `GetUploadSlots` + `CreateDraft` + `IncrementSlots` in a single Postgres tx (`SELECT ... FOR UPDATE`) to close slot-limit race completely | Low |
| 2 | Backend | `internal/modules/realtime/ws_test.go` | Switch from live `127.0.0.1:6379` Redis to `miniredis` so `go test ./... -race` is 100% green offline & in sandboxed CI | Low |
| 3 | Backend + Frontend | `auth/` + `stores/user-auth.ts` | Migrate refresh tokens from dual `localStorage`+JS cookies to backend-set `HttpOnly; Secure; SameSite=Lax` cookies (`MUSE-04`) | Medium |
| 4 | Backend | `internal/modules/importcmd/` | Enforce strict `http`/`https` scheme + private/loopback IP guard before passing URLs to `yt-dlp` (`SEC-09`) | Low |
| 5 | Backend | `internal/app/container.go` (1,043L) | Split by domain (`container_core.go`, `container_catalog.go`, `container_social.go`, `container_admin.go`) | Low |

## Tier 2 — Frontend Architecture & Performance Refactors

| # | Scope | Goal | Metric / Verification |
|---|---|---|---|
| 6 | `vite.config.ts` + lazy routes | Push main chunk further down from **`1.2 MB` → `< 600 kB`** (lazy-load `FullscreenPlayer`, `TrackFormDialog`, PrimeVue heavy widgets) | `npm run build-only` chunk report |
| 7 | `PageSearch.vue` (1,733L) + `SearchOverlay.vue` (1,598L) | Extract shared `useUnifiedSearch` composable & result components; remove duplicate UI | `vitest` + `typecheck` |
| 8 | Lyrics consolidation (`LyricsDisplay`, `SyncedLyrics`, `KaraokeLyrics`) | Merge into 1 `LyricsView` with mode toggle (`plain`/`synced`/`karaoke`) + `1.85` Persian line-height | Component test |
| 9 | Top 4 God-Components | Split `TrackFormDialog.vue` (2,483L), `PageLibrary.vue` (2,335L), `PageUserProfile.vue` (2,191L), `FullscreenPlayer.vue` (2,032L) into focused sub-components | Each file `< 600L` |
| 10 | `DESIGN.md` & A11y Sweep | Burn down remaining `outline-none` (`186`) → `--focus-ring`, `transition-all` (`65`) → explicit properties, `console.*` (`59`), TS `any` (`171`), and hardcode-free `vue-i18n` titles/toasts | `eslint` + `@axe-core/playwright` |
| 11 | `frontend/src/assets/css/fonts.css` | Consolidate to one self-hosted Persian font family (remove external Google Fonts runtime dependency) | Network tab check |
| 12 | `frontend/src/pages/app/home/` | Audit & remove any remaining unused duplicate home sections vs `components/music/home/` | `grep` + `knip` |

## Tier 3 — Data, Testing & Hygiene

| # | Scope | Goal |
|---|---|---|
| 13 | Untested backend modules (13) | Add table-driven tests for `permissions`, `moderation`, `follow`, `cacheadmin`, `importcmd` first |
| 14 | Frontend component tests | Grow from 2 component tests to cover player controls, queue, search, playlists, and `EmptyState` |
| 15 | Play-history & follow consolidation (`MUSE-12`) | Pick canonical tables (`listening_history`, `follow`) and deprecate duplicates via additive migration |
| 16 | Dead backend code | Remove unused passwordless `auth.Service.Login`/`Handler.Register` (once any legacy test refs confirmed gone) |
| 17 | Root `README.md` & local artifacts | Rewrite stale root `README.md` for submodule layout; remove stale `backend/api` (90MB) & `backend/worker` (70MB) |
| 18 | Android release hardening | Push `aeb46ec`/`397751a` to feature branch; disable `cleartext`/`allowMixedContent` in release builds |
