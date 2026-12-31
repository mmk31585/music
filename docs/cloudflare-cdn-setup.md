# Cloudflare CDN & R2 Setup for Muse Audio / Covers

> Simple guide for putting **Cloudflare CDN** (or **Cloudflare R2**) in front of Muse's S3 bucket to cut egress costs and speed up audio streaming and cover loading in Iran and globally.

Your Go backend already supports this via `S3_PUBLIC_BASE_URL` in [`backend/internal/config/storage.go`](../backend/internal/config/storage.go).

---

## Option A — Recommended: Cloudflare R2 ($0 Egress)

Cloudflare R2 is S3-compatible with **zero egress bandwidth fees** and built-in Cloudflare global caching.

1. **Create a bucket:** In **Cloudflare Dashboard → R2**, create `muse-media`.
2. **Attach a custom domain:** Go to **Bucket Settings → Public Access → Custom Domains** and attach `cdn.yourdomain.com`.
3. **Copy existing files from S3 (one-time):**
   ```bash
   rclone sync s3:your-current-bucket r2:muse-media
   ```
4. **Create an R2 API Token** with Object Read & Write permissions.
5. **Update Vercel backend environment variables** (dashboard, human-only):
   ```env
   S3_ENDPOINT=https://<account_id>.r2.cloudflarestorage.com
   S3_BUCKET=muse-media
   S3_ACCESS_KEY_ID=<r2-access-key>
   S3_SECRET_ACCESS_KEY=<r2-secret-key>
   S3_REGION=auto
   S3_PUBLIC_BASE_URL=https://cdn.yourdomain.com
   S3_PRESIGN_URLS=false
   ```
   *(Keep `S3_PRESIGN_URLS=true` if you need private signed URLs.)*
6. **Add a Cloudflare Cache Rule:**
   - **Dashboard → Caching → Cache Rules → Create rule**
   - Match: **Hostname** `equals` `cdn.yourdomain.com`
   - Cache eligibility: **Eligible for cache**
   - Edge TTL: **Override origin → 30 days** (audio/cover keys are immutable UUID paths).

---

## Option B — Keep AWS S3, Put Cloudflare CDN in Front

1. **DNS CNAME (proxied / orange cloud):**
   - Name: `cdn`
   - Target: `<your-bucket>.s3.<region>.amazonaws.com`
   - *Note:* AWS virtual-hosted access requires the bucket name to match `cdn.yourdomain.com`, **or** you can place a small **Cloudflare Worker** proxy in front that rewrites the `Host` header.
2. **Cache Rule:**
   - Match: **Hostname** `equals` `cdn.yourdomain.com`
   - Cache eligibility: **Eligible for cache**
   - Edge TTL: **30 days**
   - **Privacy warning:** Do **not** enable *"Ignore query string"* for private presigned URLs unless a Cloudflare Worker verifies a signed token first — otherwise private tracks could be cached and served publicly.
3. **Vercel backend env var:**
   ```env
   S3_PUBLIC_BASE_URL=https://cdn.yourdomain.com
   ```
4. **Redeploy** the Vercel backend so `STREAM_MODE=redirect` and cover URLs point to `https://cdn.yourdomain.com`.

---

## Verification

Verify HTTP Range support (required for instant audio seeking on Android & Web):

```bash
curl -I -H "Range: bytes=0-1023" "https://cdn.yourdomain.com/<sample-key>.mp3"
```

Expected:
- `HTTP/2 206` (Partial Content)
- `cf-cache-status: HIT` on the second request
- `accept-ranges: bytes`
