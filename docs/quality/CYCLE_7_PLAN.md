# MUSE Quality Cycle 7 Plan

> Date: 2026-12-25  
> Goal: Exercise the real Go API configured with `STORAGE_DRIVER=s3` (AWS SDK v2 `S3Storage`) against an isolated local disk-backed S3-compatible HTTP server on `127.0.0.1:19000`, testing full media lifecycle, Range `206`/`416`, security, `503` outage recovery, and concurrency.

## Environment Boundary (Transparent)
- Official `minio`, `podman`, `rclone`, `moto`, `localstack`, `seaweedfs`, and `garage` binaries are **not installed**, and Docker daemon is stopped (`DOCKER_UP=no`).
- Cycle 7 uses a disposable Node disk-backed S3-compatible HTTP server (`/tmp/muse-cycle7/s3-store/`) so the **real AWS SDK v2 `S3Storage` client** executes real HTTP `PUT`, `GET`, `HEAD`, `DELETE`, and `Range` calls. This is explicitly distinguished from an official MinIO binary or AWS S3 cloud bucket.
