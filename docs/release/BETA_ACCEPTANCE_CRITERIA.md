# MUSE — Beta Acceptance Criteria

All 6 gates must be verified before sending external Closed Beta invitations:

1. **Core Journeys Pass:** `TC-01` through `TC-10` pass on Staging with zero fatal playback/auth bugs.
2. **Security Clean:** `RB-01` (secret rotation) complete; `go test -race` security suite green; no open Critical vulnerabilities.
3. **Database & Media Reliable:** Neon staging/prod backup verified via non-prod restore drill (`RB-04c`); `STREAM_MODE=redirect` verified on S3 audio.
4. **Deployment & Rollback Tested:** Vercel staging deploy + one rollback drill executed cleanly.
5. **Observability Live:** `/api/v1/health/ready` returning `200`; Sentry capturing synthetic Staging error without PII/tokens.
6. **Clean Git State:** All Phase 4/5 changes committed on clean branches; submodule pointers reconciled.
