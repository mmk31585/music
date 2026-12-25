# Bug Registry (Updated — Quality Cycle 6)

| ID | Severity | Area | Status | Evidence |
|---|---|---|---|---|
| `Q-BUG-001` | High (P1) | Search (`/search`) | **FIXED & VERIFIED** | `02-discovery-search.spec.ts` |
| `Q-BUG-002` | Medium (P2) | Design Tokens | **FIXED & VERIFIED** | `accent="#2dd4bf"` on all 5 viewports + `useTheme.test.ts` |
| `Q-BUG-003` | Medium (P2) | Player / Search Nav | **FIXED & VERIFIED** | `track->search consoleErrors=0` |
| `Q-TEST-001` | Low | E2E Assertion | **FIXED & VERIFIED** | `07-adversarial-perf.spec.ts` |
| `Q-MOCK-001` | Low | Mock Backend | **FIXED & VERIFIED** | `muse-mock-backend.ts` `403`/`409` |
| `C4-BUG-001` | High (P1) | Listening Party Auth | **FIXED & VERIFIED** | `participant=403, unauth=401, missing=404, badStatus=400, badUuid=400` |
| `C4-GAP-001` | Medium (P2) | Realtime Sync | **FIXED & VERIFIED** | `30/30` WS deliveries (`p50=3.44ms, p95=6.74ms, p99=6.76ms`) |
| `C5-FIND-001` | Medium (P2) | Auth Refresh Reuse | **CLOSED (BY DESIGN)** | Verified bounded Redis grace (`matches_R1: true`), parallel identical hash, beyond-grace `401` + family revocation |

*Zero open code bugs.*
