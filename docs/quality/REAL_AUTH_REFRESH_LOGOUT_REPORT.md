# Real Auth Refresh & Logout Report (Cycle 5)

Executed against real Go API (`127.0.0.1:18080`), real PostgreSQL `muse_test`, and real Redis:

| Step | HTTP Status | Result |
|---|---|---|
| 3-user OTP register (`c5_host`, `c5_userb`, `c5_userc`) | **200** | Real UUIDs issued & persisted |
| `POST /api/v1/auth/refresh` (`{ refreshToken }`) | **200** | `hasNewAccess: true` |
| Reuse old `refreshToken` immediately after rotation | **200** | **Finding `C5-FIND-001`:** old refresh token was accepted after rotation (verify grace window vs missing revocation) |
| `POST /api/v1/auth/logout` (`{ refreshToken }` + Bearer) | **200** | Session revoked |
| `GET /api/v1/auth/me` after logout | **401** | **Access denied cleanly** |
