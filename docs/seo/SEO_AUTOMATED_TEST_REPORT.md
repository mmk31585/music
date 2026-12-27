# SEO Automated Test Report

- **Date:** 2026-12-27
- **Script:** `frontend/scripts/seo-check.mjs`
- **Command:** `cd frontend && node scripts/seo-check.mjs`
- **Result:** `SEO CHECK PASSED: index.html, robots.txt, and sitemap.xml (10 URLs) valid.`

## Assertions Verified
1. `index.html` contains `<title>`, Persian `<meta name="description">`, `<link rel="canonical">`, `og:title`, `og:image`, `twitter:card`.
2. Baseline `<script type="application/ld+json">` parses cleanly as valid JSON.
3. `public/robots.txt` declares an absolute HTTPS `Sitemap:` directive and disallows `/admin/`, `/auth`, `/api/`.
4. `public/sitemap.xml` has 10 unique, HTTPS canonical public URLs and leaks zero private routes (`/admin`, `/auth`, `/onboarding`, `/settings`, `/library`, `/notifications`).
5. `npm run typecheck` (`vue-tsc --noEmit -p tsconfig.app.json`) passes cleanly with exit code `0`.
