# Real Frontend-to-Backend E2E Report (Cycle 4)

## Status: **SKIPPED / DEFERRED**

Because `cycle4-full-journey.mjs` hit DTO mismatch `400`/`422` responses on playlist creation and refresh rotation (and exposed `C4-BUG-001` `500` on non-host party status update plus `C4-GAP-001` zero WS party broadcast frames), the unmocked 3-browser Playwright E2E step was skipped in Cycle 4 pending:
1. Fixing `C4-BUG-001` (`PUT /social/parties/:id/status` returning `500` instead of `403` for non-hosts).
2. Aligning the harness payload with the `playlist` and `auth/refresh` Go DTO field names.
3. Wiring party status updates to broadcast over `/api/v1/ws` (`C4-GAP-001`).

Mock-backed Playwright quality suite (`tests/e2e/quality/`) remains **17 / 17 passing**.
