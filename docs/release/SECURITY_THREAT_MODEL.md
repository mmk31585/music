# MUSE — Security Threat Model (Closed Beta Scope)

| Asset / Entry Point | Primary Threat | Current Mitigation | Residual Risk |
|---|---|---|---|
| **OTP Endpoint (`/auth/otp/*`)** | SMS bombing / cost abuse / brute force | Iranian mobile allowlist, atomic Lua rate limiters, HMAC-hashed codes, SMS limiter (`Redis+Postgres`), attempt cap | Rotate secrets (`RB-01`) |
| **JWT & Sessions** | Token theft / replay / post-logout reuse | Rotating refresh tokens, reuse detection, JTI blocklist, `sid` check, `?token=` restricted to `/stream` & `/cover` | `HttpOnly` cookie migration (`MUSE-04`) |
| **Admin / Upload APIs** | Privilege escalation / IDOR / slot bypass | Per-request DB role lookup, `adminMW`, `RegisterPrivateRoutes` deleted, `permissions` panic fixed, atomic upload slot check | Add more integration IDOR tests |
| **Internet Import (`yt-dlp`)** | SSRF against internal/cloud metadata | `ValidateExternalURL` blocks bad schemes, localhost, `.local`/`.internal`, loopback/private/link-local IPs | DNS rebinding (low for admin-only) |
| **ML Webhooks** | Forged callback / replay | HMAC-SHA256 constant-time compare + `±5 min` window (`hmac_verify.go`) | Keep `ML_SERVICE_WEBHOOK_HMAC_SECRET` rotated |
| **Browser SPA** | XSS token theft | Zero `v-html`/`eval` sinks, CSP header, Workbox excludes private APIs/streams | Dual token storage (`MUSE-04`) |
| **Media Delivery** | Unauthorized private track access | AuthZ check in `GetPlaybackTrack` before `302` presigned redirect or `206` Range proxy | Set short presign TTL in prod |
