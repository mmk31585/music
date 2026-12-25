# MUSE — Operations Runbook (Closed Beta)

| Incident | Immediate Triage | Mitigation |
|---|---|---|
| **Application Outage** | Hit `/healthz` & `/api/v1/health/ready`; check Vercel logs & status | Roll back last Vercel deployment if triggered by a deploy |
| **Database Failure** | Check Neon Console status & connection errors in logs | Confirm pooled URL; pause heavy ops; restore branch if data corruption (human-only) |
| **Media Storage Failure** | Check S3/AWS status, bucket creds/OIDC, `STREAM_MODE=redirect` | Verify presigned URL generation; fall back to maintenance notice if S3 outage |
| **Playback Problems** | Check `track_play_failed`, `/stream` HTTP codes, CORS allowlist | Confirm `CORS_ALLOWED_ORIGINS` matches exact frontend origin |
| **Authentication Failures** | Check Redis health, Kavenegar dashboard balance, `AUTH_OTP_PEPPER` | Never enable `AUTH_OTP_DEV_MODE` in prod; switch/top up SMS provider if out of credit |
| **High Error Rates** | Open Sentry top unresolved stack trace | Reproduce on Staging; revert offending deployment via Vercel Instant Rollback |
| **Failed Deployment** | Inspect CI/Vercel build logs | Promote previous healthy immutable deployment |
| **Data Restoration** | Follow [BACKUP_AND_RESTORE.md](./BACKUP_AND_RESTORE.md) | Restore to a **new branch first**; verify before switching traffic (human-only) |
