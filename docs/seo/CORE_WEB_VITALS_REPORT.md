# Core Web Vitals & Internal Linking Report

## Verified Performance Optimizations Already Applied
- **Audio Engine:** Replaced continuous 60fps `requestAnimationFrame` spin loop with a 250ms timer (`audio-engine.ts`), cutting CPU/GPU wakeups by 15x.
- **False Buffering Fix:** Gated `waiting`/`stalled` events on `HTMLMediaElement.readyState` so brief HTTP Range pauses never stall UI/playback.
- **Dynamic Cover Colors:** Added CORS fallback + per-URL failure/in-flight deduplication and `sessionStorage` caching (`useAlbumColors.ts`) for 0ms palette hydration.
- **Fonts:** `Vazirmatn` + `Inter` loaded non-blocking (`media="print"` + `onload="this.media='all'"`) with preconnect hints.
- **Route Splitting:** Every page route uses dynamic `import()` lazy chunks.
- **Caching:** Immutable 1-year `Cache-Control` on `/assets/*` and `no-cache` on `/index.html`, `/sw.js`, `/manifest.webmanifest`.

## Internal Linking Graph
- `Home` → `Explore`, `Mood Explorer`, `Popular`, `New Releases`, `Track`, `Album`, `Artist`.
- `Track` → `Artist`, `Album`, `BreadcrumbList` (`/` → `/track/:id`).
- `Album` → `Artist`, `Tracks`, `BreadcrumbList` (`/` → `/album/:id`).
- `Profile` → `Liked Tracks`, `Playlists`, `Followers`, `Following`, `Gamification`.
