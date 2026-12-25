# Release Blockers (Final — Cycles 1–7 Closure)

| ID | Severity | Area | Status | Description |
|---|---|---|---|---|
| `C4-BUG-001` | High (P1) | Listening Party Auth | **CLOSED** | Non-host returns `403`. |
| `C4-GAP-001` | Medium (P2) | Realtime Sync | **CLOSED** | Verified 30/30 real WS deliveries (`p50=3.44ms`). |
| `C5-FIND-001` | Medium (P2) | Auth Refresh Reuse | **CLOSED** | Bounded grace window + full family revocation (`401`). |
| `C7-FIND-001` | Low (P3) | Storage Outage HTTP Code | **CLOSED** | `player/handler.go` returns `404` on `ErrNotFound` and `503` on upstream storage outages (`TestStreamTrack_StatErrorsMapTo404And503`). |
| `C4-ENV-001` | Env Blocker | Official MinIO / AWS S3 | OPEN | Official `minio` binary / AWS S3 cloud bucket unavailable locally. |
| `C4-ENV-002` | Env Blocker | Physical Devices | OPEN | Physical Android/iOS validation unavailable locally. |
