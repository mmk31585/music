# MUSE — Environment Configuration Reference (No Secret Values)

## Backend (`music-backend`)
| Variable | Required in Prod? | Safe Default / Example | Notes |
|---|---|---|---|
| `APP_ENV` | YES | `production` | Controls startup guards & logging |
| `PORT` / `APP_PORT` | YES | `8080` | Vercel injects `PORT` automatically |
| `RUN_BACKGROUND_WORKERS` | YES | `false` on API / serverless | Set `true` only on dedicated worker |
| `POSTGRES_URL` | YES | *(pooled Neon URL)* | Runtime queries |
| `POSTGRES_URL_NON_POOLING` | YES (migrations) | *(direct Neon URL)* | Goose migrations only |
| `REDIS_ADDR` / `REDIS_URL` | YES | *(managed Redis)* | Rate limiter, WS tickets, OTP limiter |
| `JWT_ACCESS_SECRET` / `JWT_REFRESH_SECRET` | YES | *(>=32B random hex)* | Rotate if ever exposed |
| `AUTH_OTP_PEPPER` | YES | *(>=32B random hex)* | Startup panics if missing/short |
| `AUTH_PHONE_OTP_ENABLED` | YES | `true` | Gate OTP routes |
| `AUTH_OTP_DEV_MODE` | YES | `false` | Panics in prod if `true` |
| `SMS_PROVIDER` | YES | `kavenegar` | `fake` for local dev only |
| `KAVENEGAR_API_KEY` / `TEMPLATE` / `SENDER` | YES (prod) | *(secret manager)* | Never log full phones/OTPs |
| `CORS_ALLOWED_ORIGINS` | YES | Exact HTTPS origins | **Never wildcard `*` in prod** |
| `STORAGE_DRIVER` | YES | `s3` | `local` for local dev only |
| `STREAM_MODE` | YES | `redirect` | Offloads audio bytes to S3 presigned URL |
| `SENTRY_DSN` | Recommended | *(Sentry project DSN)* | Error tracking |

## Frontend (`music-frontend`)
| Variable | Required? | Example | Notes |
|---|---|---|---|
| `VITE_API_BASE_URL` | YES | `/api/v1` (dev) or prod HTTPS URL | Public client var (never put secrets in `VITE_*`) |
| `VITE_API_TIMEOUT_MS` | Recommended | `30000` | Matches new `30000ms` default in `client.ts` |
| `VITE_WS_URL` | Optional | *(dedicated WS host)* | Unset on Vercel → auto 5s REST polling fallback |
| `VITE_STREAM_MODE` | Optional | `redirect` (prod) / `proxy` (dev) | Matches backend |
