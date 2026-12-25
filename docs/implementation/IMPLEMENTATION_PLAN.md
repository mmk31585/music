# MUSE — Phase 4 Implementation Plan (5 Waves)

| Wave | Focus | Tasks Included | Target Repo |
|---|---|---|---|
| **Wave 1** | Engineering Foundation | `MUSE-07` (align Go `1.27.4` in Dockerfiles, remove dead `/api/v1/cron/sync` in `vercel.json`, fix `backend/docker-compose.yml` worker build, add `frontend/.github/workflows/ci.yml`, move `@playwright/test` to `devDependencies`) | Root, Backend, Frontend |
| **Wave 2** | Backend & Data Layer | `MUSE-01` (UUID PK for `upload.CreateDraft`), `MUSE-02` (atomic Redis Lua rate limiter + 40-goroutine burst race test), `MUSE-11` (delete dead `player.RegisterPrivateRoutes`), `MUSE-09` (guard `startPeriodicEnrichment` + add `STREAM_MODE=redirect` to `StreamAdminTrack`), `M-02` (remove dup middlewares & sleep in `cmd/api/main.go`) | Backend |
| **Wave 3** | Frontend & Design System | `MUSE-03` (stop `403` from destroying auth session), `MUSE-08` (`1500ms` → `30000ms` Axios timeout), `MUSE-10` (stop `auth-guard` redirecting to login on API error), `DES-06` (remove hardcoded `dir="rtl"` & `transition-all` on `PageHome.vue`), `DES-07` (MUSE fallback title & cancel focus timer in `router/index.ts`) | Frontend |
| **Wave 4** | Core Music Experience | `MUSE-13` (`hasPrevious` at `0:00` in `stores/player.ts`, prevent `play(src)` restart in `audio-engine.ts`) | Frontend |
| **Wave 5** | Integration & Stabilization | Run backend `go vet`/`go build`/`go test -race`, frontend `typecheck`/`vitest`, review diffs, document exact results & remaining blocked/deferred items | All |

## Deferred / Human-Only (Out of Autonomous Scope)
- Historical `.env` secret rotation & Vercel dashboard topology confirmation (`MUSE-06`).
- Full DB schema consolidation for dual play-history / 3 follow tables (`MUSE-12`).
- Visual token swap (`#10b981` → `#2DD4BF` + canonical Persian font choice — awaiting explicit human sign-off per Phase 3.6).
- Pushing/branching the 2 existing local Capacitor Android commits (`aeb46ec`, `397751a`).
