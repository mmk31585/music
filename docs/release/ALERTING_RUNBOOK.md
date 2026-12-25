# MUSE — Alerting Runbook (Closed Beta)

| Alert | Trigger Condition *(Beta-Scaled)* | Severity | First Action |
|---|---|---|---|
| **API Down** | `/healthz` or `/api/v1/health/ready` fails 3 consecutive checks (~2–3 min) | **SEV-1** | Check Vercel/Neon/Redis status; roll back last deploy if recent |
| **5xx Error Spike** | `> 5%` HTTP 5xx over 5 min (min 20 requests) | **SEV-1** | Inspect Sentry top stack trace; trigger rollback if regression |
| **Auth / OTP Outage** | Spike in `SMS_TEMPORARILY_UNAVAILABLE` or OTP 5xx | **SEV-1** | Check Kavenegar dashboard balance/status & Redis health |
| **Playback Failures** | Sudden jump in `track_play_failed` or `/stream` 404/500 | **SEV-2** | Verify S3 creds/OIDC, `STREAM_MODE=redirect`, and presigned URL TTL |
| **Redis Unavailable** | `/health/ready` reports redis error | **SEV-2** | Restart/inspect Redis; note API serves catalog without cache |
| **Database Saturation** | Neon connection/latency errors in logs | **SEV-1** | Confirm pooled URL is used; check for slow queries |
