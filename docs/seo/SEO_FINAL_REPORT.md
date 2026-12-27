# MUSE SEO Final Report & Deliverables

> Date: 2026-12-27 | Audited live site: `https://music-frontend-umber-delta.vercel.app/`

## 1. Executive Summary (Verified Baseline vs After)

| Check | Before (Verified Live) | After (Implemented) |
|---|---|---|
| `GET /robots.txt` | 61 bytes, pointed to wrong domain `https://muse.app/sitemap.xml`, no private disallows | Disallows `/api/`, `/admin/`, `/auth`, `/onboarding`, `/settings`, `/library`, `/notifications`, etc. + points to `https://music-frontend-umber-delta.vercel.app/sitemap.xml` |
| `GET /sitemap.xml` | **Soft-404** (`index.html`, `text/html`) | Valid static XML sitemap (`public/sitemap.xml`) with 10 canonical public routes; ready for dynamic Go backend proxy later |
| `<link rel="canonical">` | Missing | Present in `index.html` + dynamically updated per route via `src/utils/seo.ts` |
| Open Graph / Twitter Cards | Missing | Baseline in `index.html` + dynamic per-route updates in `router.afterEach` |
| JSON-LD Structured Data | Missing | Baseline `Organization` + `WebSite` (`SearchAction`) in `index.html` + typed builders (`MusicRecording`, `MusicAlbum`, `MusicGroup`, `BreadcrumbList`) in `src/utils/seo.ts` |
| Per-route `robots` directives | Every route served `index, follow` | Private/auth/admin/onboarding/404 routes automatically receive `noindex, nofollow` |
| `<meta name="description">` language | English on a `lang="fa-IR" dir="rtl"` document | Accurate Persian description matching document language |
| Automated SEO check | None | `frontend/scripts/seo-check.mjs` verifies `index.html`, JSON-LD, `robots.txt`, and `sitemap.xml` |

## 2. Rendering Strategy & Architecture
- MUSE is a **Vue 3 + Vite SPA** on Vercel.
- **Immediate fix implemented:** Complete static baseline metadata in `index.html` + dynamic client-side route metadata via `src/utils/seo.ts` + `router.afterEach`.
- **Recommended next step (Phase 2, least disruptive):** Add build-time prerendering (`vite-plugin-ssg` / Playwright prerender) or Vercel Edge Middleware metadata injection for dynamic `/track/:id`, `/album/:id`, and `/artist/:id` routes so non-JS social crawlers (Telegram, X, WhatsApp) receive track-specific `og:title` and `og:image` previews.

## 3. Route Indexability Policy
- **Indexable (`index, follow`):** `/`, `/explore`, `/ai/mood-explorer`, `/recommendations`, `/recommendations/popular`, `/recommendations/recent`, `/recommendations/best`, `/videos`, `/help`, `/privacy`, plus public `/artist/:id`, `/album/:id`, `/track/:id`, `/playlist/:id`, `/user/:id`.
- **Non-indexable (`noindex, nofollow`):** `/admin/*`, `/auth`, `/onboarding/*`, `/maintenance`, `/settings`, `/library`, `/notifications`, `/reports`, `/subscription`, `/contributions`, `/creator-dashboard`, `/upload/*`, `/gamification`, `/stats`, `/create-edit`, `/ai/playlist-generator`, `/user` (own profile), `/profile`, and 404.

## 4. Honest Limitations & External Setup Required
- **No fabricated metrics:** Paid tools (Ahrefs, Semrush, Google Search Console, Keyword Planner) were not connected in this session, so no search volumes, KD scores, or ranking positions are claimed.
- **Owner-only external steps:**
  1. Verify domain ownership in **Google Search Console** and **Bing Webmaster Tools**.
  2. Submit `https://music-frontend-umber-delta.vercel.app/sitemap.xml` (update `SITE_ORIGIN` in `src/utils/seo.ts`, `index.html`, `robots.txt`, and `sitemap.xml` when attaching a custom production domain).
  3. Add a Go backend dynamic `/api/v1/sitemap.xml` endpoint listing published tracks, albums, artists, and public playlists, then add a Vercel rewrite for `/sitemap.xml`.
  4. Never publish unauthorized copyrighted lyrics on indexable public pages.
