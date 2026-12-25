# Muse — Backend API (AGENTS.md)

> Start every session by reading this file, then `docs/agent/STATE.md`, then the last 20 lines of `docs/agent/BACKLOG.md` (or `docs/LEARNINGS.md` if present). Run `git status` + `make test` before editing.

## 1. What this is

Muse is a full-stack Persian music streaming platform. This repository is the **Go/Gin backend API** (module `music`) plus the Vue 3 SPA under `frontend/` (git submodule) and the Python ML microservice under `moja-ml-service/`.

- **Goal right now:** it works and is deployed. Polish comes later; do not add features outside an active phase.
- **Audience:** Persian + English speakers (Iranian market). Persian text must keep working everywhere: search, sorting, display.
- **Closed beta:** registration gated by `INVITE_CODE` where configured; track uploads are user-owned content (no scraping, no public catalog).
- **Non-goals for now:** payments not in scope for backend core polish, social/realtime already implemented in modules but not expanded, mobile apps out of scope.

## 2. Repo layout (monorepo shape)

The Go/Gin backend API (module `music`) lives under `backend/`; run all backend commands (`make test`, `make build`, `go ...`) from `backend/`. The root-level paths below are relative to `backend/`.

```
music/
├── backend/                    # Go/Gin backend API (module `music`)
│   ├── cmd/api/                # API server entrypoint (main.go)
│   ├── cmd/worker/             # Background worker entrypoint
│   ├── cmd/migrate/            # One-shot embedded-migration runner (compose `migrate` svc)
│   ├── internal/               # All business logic
│   │   ├── app/                # bootstrap, DI container, routes, lifecycle
│   │   ├── common/             # middleware, errors, pagination, response, validation
│   │   ├── config/             # env/config loading (godotenv + typed structs)
│   │   ├── modules/            # ~30 domain modules (catalog, auth, playlist, ...)
│   │   ├── pkg/audioinfo/      # audio metadata helpers
│   │   ├── platform/           # db, redis, opensearch, storage, ws, events, etc.
│   │   └── workers/            # async workers
│   ├── migrations/             # Goose SQL migrations
│   ├── docs/                   # architecture, agent state, swagger, audit
│   ├── Makefile                # canonical commands (run from backend/)
│   ├── Dockerfile / Dockerfile.worker
│   ├── docker-compose.yml      # pg+redis+migrate+api+worker(+frontend)
│   ├── fly.toml / railway.json / vercel.json
│   └── AGENTS.md               # backend-specific agent notes
├── frontend/                   # Vue 3 SPA (git submodule; separate AGENTS.md)
│   ├── src/
│   │   ├── assets/             # CSS (main.css, fonts.css), fonts (Vazirmatn)
│   │   ├── components/         # UI components by domain
│   │   │   ├── admin/          # Admin dialogs, forms, cards, tables
│   │   │   ├── auth/           # Login/Register forms, auth hero
│   │   │   ├── common/         # Primitives: Button, Avatar, Dialog, Form, Loader, Skeleton, etc.
│   │   │   ├── music/          # Music-specific: profile, home, player, social
│   │   │   ├── social/         # Clubs, rooms, discussions, live stage
│   │   │   ├── contribution/   # Contribution forms, leaderboard, history
│   │   │   ├── gamification/   # XP bar, badges, challenges, leaderboard
│   │   │   ├── tips/           # Tip button
│   │   │   └── video/          # Video player, cards, now playing strip
│   │   ├── composables/        # 50+ composables (useAuth, usePlayer, useLibrary, useUpload, etc.)
│   │   │   └── social/         # Social-specific composables (useStageSocket, useRoomQueueSocket)
│   │   ├── layouts/            # LayoutMusicApp, LayoutAuth, LayoutAdmin, LayoutEmpty
│   │   ├── pages/              # Page components organized by domain
│   │   │   ├── app/            # Main app pages (Home, Library, Playlists, Upload, Search, etc.)
│   │   │   │   ├── home/       # Home page sections (Hero, Trending, Mood, AI Discoveries, etc.)
│   │   │   │   └── recommendations/  # Recommendation sub-pages
│   │   │   ├── admin/          # Admin pages (Dashboard, Users, Tracks, Catalog, Ingestion, etc.)
│   │   │   ├── auth/           # Login, Register, Forgot Password
│   │   │   ├── errors/         # 404, Maintenance
│   │   │   └── onboarding/     # Genre onboarding
│   │   ├── plugins/            # Axios client, request factory
│   │   ├── router/             # Vue Router config + domain route files + middleware
│   │   │   ├── middleware/     # Auth, login, maintenance guards
│   │   │   └── routes/         # auth.ts, app.ts, admin.ts
│   │   ├── services/           # API modules, audio engine, WebSocket, storage
│   │   │   ├── api/            # Typed API modules (auth, catalog, library, uploads, social, etc.)
│   │   │   ├── player/         # Audio engine, queue manager, preload, media session
│   │   │   ├── socket/         # WebSocket client
│   │   │   └── storage/        # Safe localStorage wrapper
│   │   ├── stores/             # Pinia stores (user-auth, player, permissions, feature-flags, etc.)
│   │   ├── types/              # TypeScript type definitions
│   │   ├── utils/              # PrimeVue preset, Persian utilities, formatters, helpers
│   │   ├── locales/            # i18n (fa.json, en.json)
│   │   ├── mocks/              # MSW handlers for testing
│   │   ├── tests/              # Unit tests for composables, stores, router
│   │   ├── App.vue             # Root component with PlayerBar
│   │   └── main.ts             # App entry point
│   ├── tests/                  # Playwright e2e tests
│   ├── docs/                   # STATUS.md, TOOLING_PLAN.md
│   ├── contracts/              # Pinned openapi.json from backend
│   ├── public/                 # Static assets
│   ├── AGENT.md                # Frontend-specific agent notes
│   ├── DESIGN.md               # Visual design system ("Tehran After Dark")
│   ├── PERFORMANCE.md          # Performance guidelines
│   ├── package.json
│   ├── vite.config.ts
│   ├── tsconfig.json
│   ├── eslint.config.ts
│   ├── vitest.config.ts
│   ├── playwright.config.ts
│   ├── Dockerfile
│   ├── vercel.json
│   └── .env.example
├── moja-ml-service/            # FastAPI + Celery + Whisper
├── scripts/                    # migrate.sh, dev helpers
└── AGENTS.md                   # this file (repo root)
```

## Auth & Authorization

Auth work is governed by `backend/docs/agent/AUTH_LOOP.md` (AUTH_LOOP protocol) and tracked in `backend/docs/agent/REGRESSION.md` (regression ledger). Current implemented state and the phone+OTP decision live in `backend/docs/agent/STATE.md` and `backend/docs/agent/BACKLOG.md`.

Do not run migrations on production, rotate secrets, or change deploy config (human-only).

Anything under `frontend/` is owned by the frontend repo; do not edit it from here unless the task explicitly crosses the seam (keep the contract stable).

## 3. Stack

| Concern | Choice |
|---|---|
| Language | Go 1.27.4 (authoritative: `backend/go.mod`) |
| HTTP framework | Gin 1.12 |
| DB | PostgreSQL 17 (pgx + sqlx) |
| Migrations | Goose |
| Auth | JWT HS256 (golang-jwt v5), scrypt-style password hashing per module |
| Cache/PubSub | Redis 8 (go-redis v9) |
| Search | OpenSearch 3.2 (Go client) |
| Storage | Local or S3 (MinIO/AWS SDK v2), switchable via config |
| Events | In-process bus + transactional outbox |
| WebSocket | gorilla/websocket |
| Logging | Zap (structured, global singleton) |
| Metrics | Prometheus `/metrics` |
| Docs | Swaggo Swagger at `/swagger/*` |
| ML | Python FastAPI + Celery + Whisper (separate service) |
| Frontend | Vue 3 + Vite + Pinia + Tailwind v4 + PrimeVue |

Do not swap a stack choice without a decision note in `docs/`.

## 4. Entry points and boot (run from `backend/`)

- `cmd/api/main.go`: signal-aware server bootstrap (config, tracing, Sentry, routes, workers, graceful shutdown). Also contains Swagger glue.
- `cmd/worker/main.go`: standalone worker binary.
- `cmd/migrate/main.go`: one-shot Goose migration runner (uses the embedded `migrations` FS). Run by the compose `migrate` service before api/worker start.
- `internal/app/bootstrap.go`: assembles `App` (config, DB, Redis, logger, etc.).
- `internal/app/container.go`: manual DI (no framework); ~25 `build*` methods + `subscribeEvents()`.
- `internal/app/routes.go`: all route registration grouped by auth level.

Rules:
- Routes are registered **once** in `internal/app/routes.go`. Do not register in `main.go`.
- `main.go` is for process lifecycle, not business wiring.

## 5. Key patterns

### Module shape
Every domain module should follow:

```
module/
├── model.go
├── repository.go
├── service.go
├── handler.go
├── dto.go
├── routes.go
└── *_test.go
```

Use PascalCase exports, `-er` interfaces (`Reader`, `StorageProvider`), idiomatic Go.

### Manual DI
`NewContainer()` wires concrete implementations and subscribes cross-module events. Add new modules by adding a `buildXxx(a)` call and (if needed) event subscriptions.

### Events
Modules publish/subscribe through `events.Bus`; critical events use the transactional outbox. Never import another module's repository directly when an event fits.

### Response / errors
Standardized via `internal/common/response` and `internal/common/errors`. Keep the JSON envelope consistent.

### Config
`internal/config/*` loads from env (godotenv in dev). Validate at startup; fail fast with a readable error.

## 6. Commands (use these, not ad-hoc)

```bash
make dev            # infra-up + go run ./cmd/api
make dev-worker     # infra-up + go run ./cmd/worker
make test           # go test ./... -race -count=1
make test-coverage  # coverage profile
make lint-go        # golangci-lint
make fmt            # go fmt ./...
make build          # go build -o bin/api ./cmd/api
make build-all      # api + worker
make migrate-up     # applies goose migrations
make migrate-status
make infra-up / infra-down
make docker-up      # compose build + run

```

Frontend commands live in `frontend/` (`npm run lint`, `npx vitest run`, `npx vue-tsc --noEmit`).

CI gate: `go test ./... -race -count=1` + lint + build; coverage threshold currently 30%. Fix the first error only, then rerun.

## 6.1 Frontend Stack (run from `frontend/`)

| Concern | Choice |
|---|---|
| Framework | Vue 3 (Composition API + `<script setup>`), TypeScript strict |
| Build | Vite 7 |
| State | Pinia 3 |
| UI Components | PrimeVue 4 + Tailwind CSS v4 |
| Routing | Vue Router 4 |
| HTTP Client | Axios + custom request factory |
| Validation | Zod 4 |
| i18n | vue-i18n (fa/en, RTL-first) |
| Testing | Vitest (unit), Playwright (e2e), axe (a11y) |
| Lint/Format | ESLint + Prettier + Stylelint |

Do not swap a stack choice without a decision note in `docs/`.

## 6.2 Frontend Commands (run from `frontend/`)

```bash
npm run dev            # Vite dev server with HMR (port 5173)
npm run build          # Type-check + production build
npm run lint           # ESLint check
npm run type-check     # vue-tsc type check
npm run test:unit      # Vitest unit tests
npm run test:e2e       # Playwright e2e tests
npm run audit:ci       # Production-only npm audit
npm run api:types      # Regenerate schema.d.ts from contracts/openapi.json
npm run api:pull       # Download openapi.json from API + regenerate types
```

## 6.3 Frontend Key Patterns

### Component organization
Components are grouped by domain in `src/components/`:
- `admin/` — Admin dialogs, forms, cards, tables
- `auth/` — Login/Register forms, auth hero
- `common/` — Primitives: Button, Avatar, Dialog, Form, Loader, Skeleton, etc.
- `music/` — Music-specific: profile, home, player, social
- `social/` — Clubs, rooms, discussions, live stage
- `contribution/` — Contribution forms, leaderboard, history
- `gamification/` — XP bar, badges, challenges, leaderboard
- `tips/` — Tip button
- `video/` — Video player, cards, now playing strip

### Composable pattern
50+ composables in `src/composables/` (and `src/composables/social/`):
- Core: `useAuth`, `usePlayer`, `useLibrary`, `useUpload`, `useCatalogSearch`, etc.
- Social: `useStageSocket`, `useRoomQueueSocket`, `useSocialShare`, etc.
- Utilities: `useTheme`, `useRTL`, `usePermissions`, `useFeatureFlags`, etc.

### Service layer
`src/services/` isolates external integrations:
- `api/` — Typed API modules (auth, catalog, library, uploads, social, recommendations, etc.)
- `player/` — Audio engine, queue manager, preload, media session
- `socket/` — WebSocket client
- `storage/` — Safe localStorage wrapper

### State management
Pinia stores in `src/stores/`:
- `user-auth` — Authentication state, tokens, user profile
- `player` — Playback state, queue, history
- `permissions` — Role-based permissions
- `feature-flags` — Runtime feature flags
- `locale` — i18n locale state
- `maintenance` — Maintenance mode state
- `page-loader` — Page loading states

### Routing
Vue Router in `src/router/`:
- `routes/` — Domain route files: `auth.ts`, `app.ts`, `admin.ts`
- `middleware/` — Guards: `auth-guard`, `login-guard`, `maintenance-guard`
- Layouts: `LayoutMusicApp`, `LayoutAuth`, `LayoutAdmin`, `LayoutEmpty`

### Pages
Page components in `src/pages/` organized by domain:
- `app/` — Main app pages (Home, Library, Playlists, Upload, Search, etc.)
- `admin/` — Admin pages (Dashboard, Users, Tracks, Catalog, Ingestion, etc.)
- `auth/` — Login, Register, Forgot Password
- `errors/` — 404, Maintenance
- `onboarding/` — Genre onboarding

### i18n & RTL
- Default locale: Persian (`fa`), English (`en`) supported
- RTL-first CSS using logical properties
- Vazirmatn font self-hosted
- Locale persisted in localStorage

## 7. Database and migrations

- Goose SQL migrations in `migrations/`.
- Run via `scripts/migrate.sh {up|down|status}` (uses `DATABASE_URL`/unpooled URL), or via the self-contained `cmd/migrate` binary which embeds the migrations (the compose `migrate` service runs it once before api/worker start).
- Never run migrations inside an HTTP request.
- Never edit a migration that has already shipped; add a new one.

## 8. Environment

See `.env.example` (do not commit `.env`). Key vars:

- `APP_ENV`, `APP_HOST`, `APP_PORT`, `PORT` (Vercel injects `PORT`; config falls back to it)
- `DATABASE_SOURCE` / `POSTGRES_*`, `REDIS_ADDR`, `REDIS_PASSWORD`
- `JWT_ACCESS_SECRET`, `JWT_REFRESH_SECRET`
- `CORS_ALLOWED_ORIGINS` (exact origins, no wildcard)
- payment keys (`IDPAY_*`, `ZARINPAL_*`), ML/external service keys, storage keys
- tracing/Sentry (`SENTRY_DSN`, OTLP endpoint)

Frontend (run from `frontend/`):
- `VITE_API_BASE_URL` — API base URL (e.g., `http://localhost:3000` or production URL)

`internal/config/env`/`app.go` etc. own validation; add new fields there, not scattered.

## 9. Persians and search

`internal/.../search` and normalization helpers should follow the Persian rules: NFKC, Arabic→Persian letters, strip ZWNJ/tatweel/diacritics, digit normalization, lowercase, whitespace collapse. Keep Persian-aware search/sorting in tests.

## 10. Working agreement

For every session:

1. Read this file, `docs/agent/STATE.md`, and scan `docs/agent/BACKLOG.md`.
2. Run `git status` + `make test`.
3. **One task at a time** (one bullet of one phase). Keep commits small (< ~200 changed lines) with Conventional Commit messages.
4. After each task: run `make test` (and `go vet ./...`, `golangci-lint` when relevant). Commit only when green, then update `docs/agent/STATE.md`.
5. On 3 failed attempts on the same problem, record it in `docs/agent/BACKLOG.md`/concerns and move on.
6. Record non-trivial bugs/surprises in `docs/agent/LEARNINGS.md` (if present) append-only: `date | symptom | cause | fix | rule`.
7. Never commit secrets, real URLs/tokens in tests, disable failing tests, or add deps without noting why.
8. Validate inputs with the validator package; use parameterized SQL; avoid SQL injection; include security headers.
9. Do not work on a later concern before earlier blockers are cleared.

Tests: table-driven with `testify`; DB tests via mocks/sqlmock or real Postgres in Docker. Race detector enabled in CI.

## 11. State, docs map

- `docs/audit/` — Phase 1 technical, UX, security, performance & consolidated audit reports (`01`–`06`).
- `docs/product-strategy/` — Phase 2 strategy, personas, scope & MVP PRD (`01`–`04`).
- `docs/design/` — Phase 3 design direction, design system, tokens, components, IA, flows & screen specs (`01`–`06`).
- `docs/implementation/` — Phase 4 execution plan, progress, decisions, test results & next refactor plan.
- `docs/DECISIONS_AND_READINESS.md` — consolidated answers to technical & PO open questions.
- `docs/agent/STATE.md` — backend phase completion, build state, current blockers.
- `docs/agent/BACKLOG.md` — open issues/tasks.
- `docs/codebase/*` — generated stack/structure/conventions/concerns/testing.
- `docs/swagger.json` / `swagger.yaml` — API contract.
- Frontend has `frontend/AGENTS.md`, `frontend/DESIGN.md`, and `frontend/PERFORMANCE.md`.

Verified Phase 4 invariants (2026-12-25):
- Backend rate limiters (`RateLimitIP`, `RateLimitOptional`, `RateLimitPhone`) use a single atomic Redis Lua script (`INCR`+`PEXPIRE`+`PTTL`).
- `AuthMiddleware` accepts `?token=` strictly on `/stream` and `/cover` routes (ordinary API routes reject `?token=` with 401).
- `upload.Service.CreateDraft` uses collision-free `draft_<uuid>` PKs; `player.RegisterPrivateRoutes` is deleted; `StreamAdminTrack` supports `STREAM_MODE=redirect`.
- Frontend `request-factory.ts` only forces logout on explicit account/session revocation `403` codes; default Axios timeout is `30000ms`; main JS bundle split to `1.2 MB` (`342.92 kB` gzip).
- Design tokens follow Direction A ("Tehran After Dark": `#2DD4BF` turquoise + `#F59E0B` warm amber on obsidian surfaces).

## 12. Agent skills available in this environment

When working in this repo, prefer these installed skills:
- `muse` — project-wide Muse conventions (RTL, Dastgah, visual system).
- `muse-auth`, `muse-catalog`, `muse-player`, `muse-social`, `muse-creator`, `muse-admin`, `muse-ui`, `muse-infra` — domain specialists by area.
- `golang-*` — idiomatic Go (concurrency, errors, testing, security, etc.).
- `vue`, `nuxt-ui` (if frontend work), `playwright` for E2E.
- `code-review-and-quality`, `security-and-hardening`, `test-driven-development`.

## 13. Human-only tasks

Stop and ask the human for:
- Secret rotation / credential management.
- Running migrations against production Neon.
- Vercel/Fly/Railway project linking and dashboard configuration.
- Production deploy sign-off and rollback decisions.
- Any change that breaks the frontend contract (`docs/swagger.json`).

## 14. Safety notes

- Do not log tokens, passwords, or PII.
- CORS origins must be exact; never wildcard in production.
- **Streaming model (hybrid):** Production uses `STREAM_MODE=redirect` — `GET /stream` authenticates+authorizes, then replies 302 to a short-lived presigned URL (default 1h TTL). Local dev/fallback uses `STREAM_MODE=proxy` — audio bytes stream through Go via `http.ServeContent` + `Storage.GetObjectRange` (never `io.ReadAll` a full audio object). The legacy note "audio never streams through this API" no longer applies; redirect mode is the production default. See `docs/adr/streaming-model.md`.
- Vercel deployment note: Vercel Go server must listen on `PORT` when provided (config falls back to it); provided `APP_PORT` can override in dev.
- External services can be down; ML/lyrics calls must not break core track endpoints.

---

Maintenance: If a subsequent session discovers this file is stale or wrong (build commands changed, new env vars, new module), edit it in the same commit as the change. Keep this file under ~400 lines.

Today's date: Fri Dec 25 2026