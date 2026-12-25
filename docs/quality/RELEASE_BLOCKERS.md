# Release Blockers (Updated — Cycle 6)

| ID | Severity | Area | Status | Description |
|---|---|---|---|---|
| `C4-BUG-001` | High (P1) | Listening Party Auth | **CLOSED** | Non-host returns `403`. |
| `C4-GAP-001` | Medium (P2) | Realtime Sync | **CLOSED** | Verified 30/30 real WS deliveries (`p50=3.44ms`). |
| `C5-FIND-001` | Medium (P2) | Auth Refresh Reuse | **CLOSED** | Verified bounded grace window + full token-family revocation (`401`) beyond grace. |
| `C4-ENV-001` | Env Blocker | Object Storage | OPEN | Live MinIO / AWS S3 server unavailable locally (`TestS3Storage_HTTPContract` verified over `httptest`). |
| `C4-ENV-002` | Env Blocker | Physical Devices | OPEN | Physical Android/iOS validation unavailable locally. |
