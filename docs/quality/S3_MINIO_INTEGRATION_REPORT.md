# S3 / MinIO Integration Report (Cycle 6)

## Live Server Availability

- `minio`, `mc`, `aws`, and Docker daemon are **not installed / not running** locally.
- Live MinIO / AWS S3 server validation remains **unverified (env blocker)**.

## Verified Over Real HTTP (`backend/internal/platform/storage/s3_contract_test.go`)

Added `TestS3Storage_HTTPContract` exercising the real AWS SDK v2 `NewS3Storage` client (`UsePathStyle: true`) against an `httptest.Server`:
- `Upload` (2,048-byte WAV, `audio/wav`)
- `GetObject` (exact byte length + SHA-256 checksum match)
- `GetObjectRange(ctx, key, 0, 1024)` (HTTP `206`, `1024` bytes)
- Missing object error handling (`404 NoSuchKey`)
- Storage unavailable error handling (`503 ServiceUnavailable`)
- `Delete` + post-delete `404` confirmation

- **Result:** `go test -race -count=1 ./internal/platform/storage/...` -> **PASS (`1.081s`)**.
