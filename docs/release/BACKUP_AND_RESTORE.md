# MUSE — Backup & Restore Procedure

> **Status:** Procedure documented — **live restore drill NOT executed in this offline sandbox (required before Beta go-live: `RB-04c`).**

## 1. PostgreSQL (Neon)
- **Automated backups:** Rely on Neon Point-in-Time Recovery (PITR) / branch snapshots (verify retention window in Neon Console — recommend `>= 7 days` for Beta).
- **Manual pre-migration snapshot:** Before any risky migration, create a named Neon branch (e.g., `pre-mig-YYYYMMDD`).
- **Restore drill (Non-Production ONLY):**
  1. Restore/branch from target timestamp into a new Neon branch `restore-drill-YYYYMMDD`.
  2. Point a staging API instance at the restored branch URL.
  3. Verify `GET /api/v1/health/ready` → `200`, check row counts (`users`, `tracks`, `playlists`), and run smoke playback.
  4. Record restore duration (RTO) and data freshness (RPO).

## 2. Object Storage (S3 / MinIO)
- Enable **bucket versioning** on production audio/cover buckets to protect against accidental overwrites/deletes.
- Never allow public write access; keep media reads gated via presigned URLs (`STREAM_MODE=redirect`).

## 3. Redis
- Ephemeral state only (cache, rate-limit counters, WS tickets, grace refresh cache). No permanent backup required — app degrades gracefully on cold Redis.
