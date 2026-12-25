# MUSE — Security & Reliability Test Results

> **Verified:** 2026-12-25 (all executed tests pass with `-race`)

| Test / Suite | What It Verifies | Result |
|---|---|---|
| `TestRateLimitIP_ConcurrentBurstAtomic` | 40 concurrent goroutines vs limit 5: exactly 5 pass, 35 return `429` | ✅ **PASS (`-race`)** |
| `TestAuthMiddleware_QueryTokenRestrictedToMediaPaths` | `/auth/me?token=` → `401`; `/stream?token=` & `/cover?token=` → `200` | ✅ **PASS (`-race`)** |
| `TestValidateExternalURL` (15 cases) | Blocks `file://`, `ftp://`, `localhost`, `.local`, `.internal`, `127.0.0.1`, `[::1]`, `169.254.169.254`, RFC1918, `0.0.0.0` | ✅ **PASS (`-race`)** |
| `TestServiceCreateDraft_*` (3 new cases) | UUID uniqueness, slot rollback on DB error, `429` at slot limit | ✅ **PASS (`-race`)** |
| `TestPermissionsMiddleware_NoPanicOnMissingUserID` (4 cases) | No panic on missing `auth_user_id`; `401`/`403` enforced | ✅ **PASS (`-race`)** |
| `TestWSRevokedSession`, `TestWSRevokedDuringConnection`, `TestWSUserIsolation` | Revoked WS closes; User A never receives User B's events (`miniredis`) | ✅ **PASS (`-race`)** |
| `TestHandleCoverCallback` (3 cases) | Rejects bad JSON & invalid UUID (`400`) | ✅ **PASS (`-race`)** |
| `TestReactionsHandler_RejectsInvalidBody` | Rejects malformed JSON (`400`); 500 text sanitized | ✅ **PASS (`-race`)** |
| `request-factory.test.ts` (2 cases) | Standard `403` preserves session; `SESSION_REVOKED` forces logout | ✅ **PASS** |
| `guards.test.ts` (8 cases) | Auth/permission route guards | ✅ **PASS** |

*Not run offline:* live DAST scan, `trivy` container image scan (runs in CI), live Kavenegar SMS burst test.
