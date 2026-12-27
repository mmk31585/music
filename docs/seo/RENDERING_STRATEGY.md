# MUSE Rendering Strategy & Production Domain Guide

## Current Architecture
- **Frontend:** Vue 3 + Vite 7 SPA (`https://music-frontend-umber-delta.vercel.app/`).
- **Risk observed:** Non-JS crawlers (Telegram, X, WhatsApp link previews) see only the static `index.html` shell.

## Recommended Phased Path (Least Disruptive)
1. **Done (Phase 1):** Rich Persian static baseline in `index.html` (`<title>`, description, canonical, Open Graph, Twitter Card, `Organization` + `WebSite` JSON-LD) + dynamic per-route metadata & JSON-LD in `frontend/src/utils/seo.ts` (`router.afterEach` + `PageTrack.vue`).
2. **Next (Phase 2 — No full rewrite):** Add a lightweight **Vercel Edge Middleware / Serverless OG-tag injector** for `/track/:id`, `/album/:id`, and `/artist/:id` that fetches track metadata from the Go backend and injects route-specific `<title>`, `og:title`, `og:image`, and `canonical` directly into the initial HTML for crawlers.
3. **Future (Phase 3):** When a custom production domain is attached, update `SITE_ORIGIN` in `frontend/src/utils/seo.ts`, `index.html`, `robots.txt`, and `sitemap.xml`, and add `X-Robots-Tag: noindex` on `*.vercel.app` preview deployments.

## Production Domain Verification Checklist
1. Choose one canonical hostname (e.g., apex or `www` — never both).
2. Redirect HTTP→HTTPS and duplicate hostname→canonical (301/308).
3. Verify property in Google Search Console & Bing Webmaster Tools.
4. Submit `/sitemap.xml` and inspect `/`, `/explore`, `/ai/mood-explorer`, and 1 sample track/album/artist URL.
