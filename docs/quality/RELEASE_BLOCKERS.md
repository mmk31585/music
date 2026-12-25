# Release Blockers (Updated — Cycle 7)

| ID | Severity | Area | Status | Description |
|---|---|---|---|---|
| `C4-BUG-001` | High (P1) | Listening Party Auth | **CLOSED** | Non-host returns `403`. |
| `C4-GAP-001` | Medium (P2) | Realtime Sync | **CLOSED** | Verified 30/30 real WS deliveries (`p50=3.44ms`). |
| `C5-FIND-001` | Medium (P2) | Auth Refresh Reuse | **CLOSED** | Bounded grace window + full family revocation (`401`). |
| `C7-FIND-001` | Low (P3) | Storage Outage HTTP Code | **OPEN (NEW)** | Upstream S3 `503` during stream mapped to `404` instead of `502`/`503` (no crash, no secret leak, recovered cleanly to `206`). |
| `C4-ENV-001` | Env Blocker | Official MinIO / AWS S3 | OPEN | Official `minio` binary / AWS S3 cloud bucket unavailable locally (verified against local S3-compatible HTTP server in Cycle 7). |
| `C4-ENV-002` | Env Blocker | Physical Devices | OPEN | Physical Android/iOS validation unavailable locally. |
