# MUSE — Phase 5.4: Monitoring, Analytics & Observability

## 1. Already Wired in Code (Verified)
- **Structured Logging:** Zap (`internal/platform/logger`) with `GinZapLogger` (excludes `/api/v1/ws` query strings) + `GinRequestID` correlation IDs + `log.Sync()` on shutdown.
- **Error Tracking:** Sentry initialized via `sentry.Init` in `backend/cmd/api/main.go:67` when `SENTRY_DSN` is set.
- **Tracing:** OpenTelemetry initialized via `tracing.Init` (`cmd/api/main.go:56`) + `otelgin.Middleware("music-api")`.
- **Metrics:** Prometheus endpoint exposed at `GET /api/v1/metrics` (`backend/internal/app/routes.go:59`).
- **Health Checks:** `GET /healthz` (process liveness), `GET /api/v1/health`, `/health/live`, `/health/ready` (verifies Postgres + Redis; unit-tested).

## 2. PII & Secret Logging Rules
- **Never log:** passwords, OTP codes, full phone numbers (mask last 4 digits), access/refresh tokens, HMAC secrets, or raw `/stream`/`/ws` query strings.
- **Frontend:** Avoid sending raw `Authorization` headers or user tokens in Sentry breadcrumbs.

## 3. Recommended Closed Beta Dashboards (Zero New Paid Tools Required)
1. **API Health:** Request rate, 4xx/5xx ratio, p50/p95/p99 latency per route group, `/health/ready` uptime.
2. **Errors:** Sentry unresolved issues grouped by release SHA (backend + frontend).
3. **Infra:** Neon active connections (watch `MaxConns=4` serverless cap), Redis connectivity & memory, S3 error rate.
4. **Media & Playback:** `/stream` status codes (`302` / `206` / `404` / `5xx`), `playback_error` event count.
5. **Product Activation:** OTP funnel, search zero-result %, first-play conversion, D1/D7 return rate (see [ANALYTICS_EVENT_SPEC.md](./ANALYTICS_EVENT_SPEC.md)).
