# Google Search Console & Analytics Setup Guide

> External owner-only setup (not claimed verified without account access).

## 1. Google Search Console
1. Go to https://search.google.com/search-console and add property:
   - Use **Domain property** once your custom production domain is attached (recommended).
   - Or **URL-prefix property** for `https://music-frontend-umber-delta.vercel.app/` during beta.
2. Complete DNS TXT or HTML meta tag verification.
3. Open **Sitemaps** and submit: `sitemap.xml`.
4. Use **URL Inspection** on:
   - `/`
   - `/explore`
   - `/ai/mood-explorer`
   - One public `/track/:id` and `/album/:id` page.

## 2. Bing Webmaster Tools
- Import directly from Google Search Console (1-click sync).

## 3. Recommended SEO Conversion Events
- `organic_landing_viewed` (landing page path + referrer)
- `organic_playback_started`
- `organic_registration_completed`
- `organic_onboarding_completed`
- `organic_user_returned`

## 4. Custom Domain Migration Checklist
When moving off `*.vercel.app`:
1. Update `SITE_ORIGIN` in `frontend/src/utils/seo.ts`.
2. Update canonical, `og:url`, `og:image`, and JSON-LD URLs in `frontend/index.html`.
3. Update `Sitemap:` in `frontend/public/robots.txt`.
4. Regenerate `frontend/public/sitemap.xml` with the new domain.
5. Set `X-Robots-Tag: noindex, nofollow` on preview/staging deployments.
