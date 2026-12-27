# MUSE SEO Baseline Audit

- **Live URL:** `https://music-frontend-umber-delta.vercel.app/`
- **Stack:** Vue 3, TypeScript, Vite 7, Vue Router 4, Pinia 3, Tailwind v4, PrimeVue 4, Go/Gin backend, PostgreSQL, Redis, S3 object storage.
- **Verified HTTP Findings (2026-12-27):**
  - `GET /`: `200 OK`, `content-type: text/html`, `4842` bytes, SPA boot shell.
  - `GET /robots.txt`: `200 OK`, `61` bytes — pointed to wrong domain `https://muse.app/sitemap.xml`.
  - `GET /sitemap.xml`: `200 OK`, `content-type: text/html` (Vercel SPA catch-all rewrite served `index.html` instead of XML — soft-404).
- **Verified HTML Findings:**
  - `<html lang="fa-IR" dir="rtl">` had English `<meta name="description">`.
  - Missing `<link rel="canonical">`, `og:*`, `twitter:*`, and `application/ld+json`.
  - Single global `<meta name="robots" content="index, follow" />` applied to private, auth, and admin routes.
- **Security/Asset Note:** Legacy `frontend/public/music.ico` is `183 KB` and can be removed once confirmed unused.
