# Real MinIO / S3-Compatible Integration Report (Cycle 7)

> Date: 2026-12-25  
> Infrastructure: Real Go API (`STORAGE_DRIVER=s3`, `STREAM_MODE=proxy`, AWS SDK v2 `S3Storage`) + isolated PostgreSQL `muse_test` (`:55432`) + Redis (`:56379`) + local disk-backed S3-compatible HTTP server (`127.0.0.1:19000`, `/tmp/muse-cycle7/s3-store/`).

## Environment Transparency
- Official `minio`, `podman`, `rclone`, `moto`, `localstack`, `seaweedfs`, and `garage` binaries are not installed locally, and Docker daemon is stopped.
- Tests ran against a real HTTP S3-compatible disk-backed test server exercising the **real AWS SDK v2 `S3Storage` client**.

## Results
- **Seed:** `small: 200 (48,044 B)`, `large: 200 (240,044 B)`
- **Full GET checksum match:** Small & Large **`shaMatch: true`**, `magic: "RIFF"`
- **Range `206` / `416`:** Head `bytes=0-1023` (`206`, `1024 B`), Mid-seek `bytes=8192-16383` (`206`, `8192 B`, `midShaMatch: true`), Out-of-bounds (`416`)
- **Outage (`503`) & recovery:** Outage returned `404` (`secretInOutageBody: false`), restored immediately to **`206`**
