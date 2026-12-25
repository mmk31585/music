# MUSE — Phase 5.3: Security & Reliability Hardening

> **Date:** 2026-12-25  
> **Honesty Rule:** No system is claimed "100% secure." Verified fixes and remaining unresolved risks are clearly separated.

## 1. Hardened Controls (Verified in Code)
- **Authentication & Sessions:** Phone+OTP HMAC-hashed codes (`AUTH_OTP_PEPPER >= 32B`), rotating refresh tokens with reuse grace window & LRU session cap, JTI blocklist & `sid` revocation check on every request, per-request DB role/status check (`auth/middleware.go`).
- **Rate Limiting (`MUSE-02`):** Single atomic Redis Lua script (`INCR`+`PEXPIRE`+`PTTL`) across `RateLimitIP`, `RateLimitOptional`, and `RateLimitPhone` — zero TOCTOU race.
- **Query Token Scoping (`MUSE-05`):** `AuthMiddleware` accepts `?token=` strictly on `/stream` and `/cover` routes; ordinary API routes return `401`.
- **Authorization & Panic Defense:** Deleted dead `player.RegisterPrivateRoutes` (`MUSE-11`); replaced 3 unchecked `userIDValue.(string)` assertions in `permissions/middleware.go` with `c.GetString("auth_user_id")`.
- **Upload & Concurrency (`MUSE-01`):** Collision-free `draft_<uuid>` PK + atomic `WHERE used_slots < max_slots` reservation + slot rollback on insert failure.
- **SSRF Defense (`SEC-09`):** `importcmd.ValidateExternalURL` blocks non-`http`/`https` schemes, `localhost`, `.local`/`.internal`, loopback, RFC1918, link-local (`169.254.169.254`), and unspecified IPs before invoking `yt-dlp`.
- **SQL & Error Hygiene:** Strict `switch` allowlist verified in `contribution/repository.go` (`SEC-11`); raw 500 error sanitized in `reactions/handler.go`; zero XSS sinks (`v-html`/`eval`) in `frontend/src/`.
- **Webhooks & Headers:** Constant-time HMAC-SHA256 + `±5 min` replay window (`hmac_verify.go`); `SecurityHeaders()` (CSP, HSTS, `nosniff`, `DENY`, `CORP`, `COOP`).
- **Frontend Auth Resilience:** Ordinary HTTP `403` no longer destroys the session (`MUSE-03`); transient `auth-guard` errors never redirect to `/auth` (`MUSE-10`).

## 2. Remaining Unresolved Risks
| Risk | Severity | Status / Next Step |
|---|---|---|
| Historical backend `.env` secrets in Git history (`RB-01` / `MUSE-06`) | **Critical** | **Human-only:** rotate prod JWT/DB/SMS/S3 keys |
| Dual token persistence (`localStorage` + non-`HttpOnly` JS cookie) (`MUSE-04`) | **High** | Migrate refresh token to `HttpOnly` backend cookie (P1 before Public Web) |
| Android `cleartext: true` / `allowMixedContent: true` (`capacitor.config.ts`) | **Medium** | Disable before any release APK |
| `RateLimit*` fails open if Redis is `nil` | **Medium** | Acceptable for catalog; add fallback/fail-closed on auth/OTP if Redis outages occur |
| DNS-rebinding SSRF edge case on `yt-dlp` | **Low** | Static IP check blocks literals; consider resolving DNS in worker for public launch |
