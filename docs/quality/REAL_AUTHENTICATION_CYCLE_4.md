# Real Authentication Report (Cycle 4)

Executed against the real Go API (`127.0.0.1:18080`), real PostgreSQL `muse_test` (`:55432`), and real Redis (`:56379`). Dev OTP codes were read strictly from `/tmp/muse-cycle4/api.log` (never exposed in HTTP responses).

## Verified Evidence

| Step | HTTP Status | Observed Result |
|---|---|---|
| `POST /api/v1/auth/otp/request` (×3 users) | **200** | Returned `{ requestId, expiresIn, resendAfter }` |
| Invalid OTP (`000000`) | **401** | `code: "OTP_INVALID"` |
| `POST /api/v1/auth/otp/resend` | **200** | Issued new `requestId: "6a55ab67-638e-4a95-9026-c979c78164f5"` and invalidated previous code (`401 OTP_INVALID`) |
| `otp/verify` + `otp/complete` + `GET /auth/me` (`c4_owner`) | **200** | `userId: "5d09b45c-5336-42a0-b1f6-7ba665c58176"` |
| `otp/verify` + `otp/complete` + `GET /auth/me` (`c4_collab`) | **200** | `userId: "dee8a2a1-a64f-45c4-8e42-e80c247e18f3"` |
| `otp/verify` + `otp/complete` + `GET /auth/me` (`c4_outsider`) | **200** | `userId: "035cd147-b198-49a0-9369-5e2cf575e800"` |
| DB verification (`psql`) | — | `SELECT count(*) FROM users;` = **`3`** |

## Harness Payload Notes (Unverified Live)

- `POST /auth/refresh` returned `422` and `POST /auth/logout` returned `400` due to request-body field-name mismatch in the harness (`refresh_token` vs camelCase DTO). Retest with exact DTO field names before claiming live refresh-rotation/logout verification.
