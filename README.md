# MUSE — Persian Music Streaming Platform

> A Persian-first, RTL-first music streaming & discovery platform — built with a **Go/Gin backend API**, a **Vue 3 SPA/PWA frontend**, and an optional **Python FastAPI/Celery ML microservice**.

---

## Repository Structure (Parent Umbrella Repo + Git Submodules)

```text
music/                          # Parent umbrella repo (mmk31585/music)
├── backend/                    # Git submodule -> mmk31585/music-backend (Go 1.27.4 / Gin)
│   ├── cmd/{api,worker,migrate}/
│   ├── internal/{app,common,config,modules,platform,workers}/
│   ├── migrations/             # 82 Goose SQL migrations
│   ├── Dockerfile              # Multi-stage (CMD_DIR=api|worker + migrate target)
│   └── Makefile
├── frontend/                   # Git submodule -> mmk31585/music-frontend (Vue 3 / Vite 7)
│   ├── src/                    # Pages, components, composables, Pinia stores, services
│   ├── android/                # Capacitor 9 Android project (local work)
│   ├── DESIGN.md               # "Tehran After Dark" visual design guide
│   └── package.json
├── moja-ml-service/            # Python >=3.12 FastAPI + Celery + faster-whisper (inline)
├── docs/
│   ├── audit/                  # Phase 1 technical, UX, security & final audits
│   ├── product-strategy/       # Phase 2 strategy, personas, scope & MVP PRD
│   ├── design/                 # Phase 3 design direction, tokens, IA, flows & screen specs
│   ├── implementation/         # Phase 4 progress, decisions, test results & refactor plan
│   └── DECISIONS_AND_READINESS.md
├── docker-compose.yml          # Canonical full-stack local dev (pg, redis, minio, api, worker, fe, ml)
├── vercel.json
└── AGENTS.md                   # Working agreement & agent instructions
```

---

## Tech Stack

| Layer | Technologies |
|---|---|
| **Backend** | Go **`1.27.4`**, Gin `1.12`, PostgreSQL 17 (`pgx/v5` + `sqlx`), Goose, Redis, OpenSearch, S3/MinIO/local storage, Kavenegar OTP, Zap, Prometheus, OpenTelemetry, Sentry |
| **Frontend** | Vue `3.5`, TypeScript `5.9`, Vite `7`, Pinia `3`, PrimeVue `4`, Tailwind CSS `v4`, Axios, Zod `4`, `vue-i18n` (`fa-IR` RTL / `en` LTR), `vite-plugin-pwa`, Vitest, Playwright |
| **ML Service** | Python `>=3.12` (`uv`), FastAPI, Celery + Redis, `faster-whisper`, `librosa`, `pgvector` |

---

## Quick Start

### Full Stack (Docker Compose)
```bash
git clone --recurse-submodules https://github.com/mmk31585/music.git
cd music
cp backend/.env.example backend/.env
cp frontend/.env.example frontend/.env
docker compose up --build
```

### Local Dev (Backend + Frontend Separately)
```bash
# Backend (run from backend/)
cd backend
go run ./cmd/api
# Tests & checks
go vet ./...
go build ./...
go test ./... -race -count=1

# Frontend (run from frontend/)
cd frontend
npm ci
npm run dev          # http://localhost:3000 (proxies /api/v1 -> :8080)
# Tests & checks
npm run typecheck
npx vitest run
npm run build-only
```

---

## Key Documentation
- **Agent Rules & Invariants:** [AGENTS.md](./AGENTS.md)
- **Frontend Visual System:** [frontend/DESIGN.md](./frontend/DESIGN.md)
- **Audit & Roadmap:** [docs/audit/06-final-audit-and-roadmap.md](./docs/audit/06-final-audit-and-roadmap.md)
- **MVP PRD:** [docs/product-strategy/04-muse-mvp-prd.md](./docs/product-strategy/04-muse-mvp-prd.md)
- **Design Handoff:** [docs/design/06-design-review-and-handoff.md](./docs/design/06-design-review-and-handoff.md)
- **Implementation Status:** [docs/implementation/PROGRESS.md](./docs/implementation/PROGRESS.md) & [docs/implementation/NEXT_REFACTOR_PLAN.md](./docs/implementation/NEXT_REFACTOR_PLAN.md)
- **Open Decisions:** [docs/DECISIONS_AND_READINESS.md](./docs/DECISIONS_AND_READINESS.md)
