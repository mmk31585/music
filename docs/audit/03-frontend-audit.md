# MUSE — Phase 1.3: Frontend Technical Audit

> **Date:** 2026-12-25  
> **Target:** `frontend/` (`github.com/mmk31585/music-frontend`, `main` @ `397751a` — **2 commits ahead of `origin/main` `c151f21`**).  
> **Production URL:** `https://music-frontend-umber-delta.vercel.app/`  
> **Scope:** Read-only audit. No code, designs, or dependencies were modified.  
> **Evidence Policy:** Every finding cites verified file paths, line numbers, or measured outputs from this session.

---

## 1. Architecture Overview

Verified stack from `frontend/package.json`:
- **Framework / Build:** Vue `^3.5.28` (Composition API), Vite `^7.3.1`, `vite-plugin-pwa ^1.3.0`, TypeScript `~5.9.0`.
- **State & Routing:** Pinia `^3.0.4` (12 stores), Vue Router `^4.6.3` (modular routes: `admin.ts`, `app.ts`, `auth.ts`; 3 global guards).
- **UI & i18n:** PrimeVue `^4.5.4`, `@primeuix/themes ^1.2.5`, Tailwind CSS `^4.2.0`, `lucide-vue-next ^0.552.0`, `vue-i18n ^11.4.6` (RTL-first `fa-IR` / `en`).
- **Networking & Validation:** Axios `^1.13.5`, Zod `^4.3.6`, `openapi-typescript ^7.13.0` (`src/api/schema.d.ts` = 16,045 lines).
- **Mobile:** Capacitor `^9.2.1` (`@capacitor/core`, `@capacitor/android`, `ir.muse.app`, `MUSE`).
- **Testing:** Vitest `^4.1.9`, `@vue/test-utils ^2.4.11`, MSW `^2.15.0`, Playwright `^1.65.1` (`tests/e2e/`).

Directory shape: `src/{api,assets,components,composables,factories,features,layouts,locales,mocks,pages,plugins,router,services,stores,tests,types,utils}` (142,045 total lines of `.ts`/`.vue` in `src/`).

---

## 2. Audit Findings by Severity

### Critical Findings

#### FE-C01. Any HTTP `403 Forbidden` logs the user out and destroys their session
- **Evidence:** `frontend/src/plugins/client/request-factory.ts:116-129`.
- **Impact:** Any ordinary authorization/RBAC failure (e.g., creator/admin/feature permission denied on a single endpoint) invokes `resetAuthStore()`, `clearAuthToken()`, shows `"جلسه منقضی شده..."` ("Session expired"), and redirects to login — breaking normal app navigation and misleading users.
- **Recommended improvement:** Distinguish `403` error codes from the backend: only force logout on explicit session-revoked/account-suspended/disabled codes; for standard permission denials, show an access-denied message and reject without clearing auth state.

#### FE-C02. Tokens persisted in BOTH `localStorage` AND JS-readable cookies (`secure: true`, non-`HttpOnly`)
- **Evidence:** `frontend/src/stores/user-auth.ts:152-176`.
- **Impact:** Storing both `access_token` and `refresh_token` in `localStorage` **and** client-written cookies doubles XSS token-theft exposure. Additionally, `secure: true` causes cookies to silently fail on plain HTTP local/LAN dev origins.
- **Recommended improvement:** Prefer `HttpOnly; Secure; SameSite=Lax` cookies issued by the backend for refresh tokens, keeping only the short-lived access token in memory (or a single documented storage mechanism for Capacitor/mobile). Never duplicate tokens across both `localStorage` and JS cookies.

---

### High Findings

#### FE-H01. Main JS bundle is `1.7 MB` (no code splitting / manual chunks)
- **Evidence:** Built `frontend/dist/assets/index-yLxO8Idr.js` = **`1.7 MB`** (`dist/assets/` total = `5.5 MB`, `index-41--J9hD.css` = `381 KB`, `PageAdminIngestion-BF9kYjQK.js` = `269 KB`). `frontend/vite.config.ts:11-18` sets `chunkSizeWarningLimit: 1000` with no `manualChunks` configuration.
- **Impact:** Heavy initial download and parse time on mobile and slower Iranian networks; larger precache footprint for Workbox PWA service worker.
- **Recommended improvement:** Add acyclic `manualChunks` splitting (e.g., `primevue`, `vue-vendor`, `music-metadata`), lazy-load heavy admin/editor routes and modals (`TrackFormDialog.vue`, `FullscreenPlayer.vue`), and lower `chunkSizeWarningLimit` back to `500`.

#### FE-H02. Default Axios timeout of `1500` ms causes premature failures on cold starts
- **Evidence:** `frontend/src/plugins/client/client.ts:4`: `const REQUEST_TIMEOUT = Number(import.meta.env.VITE_API_TIMEOUT_MS ?? 1500)`.
- **Impact:** If `VITE_API_TIMEOUT_MS` is unset in any build (web or Capacitor Android), requests abort after 1.5 seconds — guaranteed failures on serverless Vercel Go cold starts and mobile networks.
- **Recommended improvement:** Raise the default fallback to `15000` ms (`15s`) or `30000` ms (`30s`, matching `.env.example`), with per-request overrides for long uploads.

#### FE-H03. `auth-guard.ts` fetches permissions uncached on every navigation and logs users out on API errors
- **Evidence:** `frontend/src/router/middleware/auth-guard.ts:47-61`.
- **Impact:** Every route with `meta.requiresPermission` triggers a fresh `getMyAccess()` network request. Worse, the bare `catch` block redirects any transient 500/timeout/offline error to `{ name: 'auth' }` (login screen).
- **Recommended improvement:** Cache permissions in the Pinia `permissions` store (with TTL/invalidation on role/auth change), and show an error/retry view on transient failures rather than redirecting to login.

#### FE-H04. God-components severely exceed maintainable complexity thresholds
- **Evidence:** Line counts measured across `frontend/src/`:
  - `src/components/admin/TrackFormDialog.vue`: **2,483 lines**
  - `src/pages/app/PageLibrary.vue`: **2,335 lines**
  - `src/pages/app/PageUserProfile.vue`: **2,191 lines**
  - `src/pages/onboarding/PageGenreOnboarding.vue`: **2,139 lines**
  - `src/components/music/player/FullscreenPlayer.vue`: **2,032 lines**
  - `src/pages/app/PageSearch.vue`: **1,733 lines**
  - `src/components/music/catalog/SearchOverlay.vue`: **1,598 lines**
  - `src/pages/app/PagePlaylistDetail.vue`: **1,463 lines**
  - `src/pages/admin/PageAdminTracks.vue`: **1,435 lines**
  - `src/stores/player.ts`: **1,160 lines**
- **Impact:** Hard to review, slow IDE/typecheck performance, elevated bug & regression rate, and heavy component re-render trees.
- **Recommended improvement:** Incrementally decompose the top 5 files into focused sub-components and composables (e.g., split `FullscreenPlayer` into artwork/controls/lyrics/queue panels; split `TrackFormDialog` into metadata/media-upload/credits sections).

#### FE-H05. No CI workflow in `music-frontend` + unpushed Capacitor Android commits + tracked `.env.*` files
- **Evidence:** No `.github/workflows/` exists in `frontend/`; `git -C frontend log origin/main..HEAD` shows 2 unpushed commits (`aeb46ec`, `397751a`); `git -C frontend ls-files` shows `.env.android` and `.env.vercel` tracked in Git.
- **Impact:** Regressions in TypeScript, ESLint, Vitest, or Vite build can merge unchecked; parent repo submodule pointer is drifted; tracking non-example `.env.*` files risks accidental secret leaks.
- **Recommended improvement:** Add a `frontend/.github/workflows/ci.yml` running `npm ci`, `typecheck`, `lint`, `test:unit:run`, and `build-only`; push or branch the Android commits cleanly; verify `.env.android`/`.env.vercel` hold only public `VITE_*` vars (or untrack them).

---

### Medium Findings

#### FE-M01. TypeScript safety gaps: `171` uses of `any` and lax lint threshold (`--max-warnings 1000`)
- **Evidence:** `grep` count of `:\s*any\b|\bas\s+any\b|<any>` across `frontend/src/` = **171**; `frontend/package.json:18` runs `eslint . --max-warnings 1000`.
- **Impact:** Weakens strict type guarantees and lets lint warnings accumulate silently across PRs.
- **Recommended improvement:** Tighten `--max-warnings` downward in stages (e.g., ratchet to current count, then burn down) and replace `any` with generated `schema.d.ts` or Zod-inferred types starting in `plugins/client/` and `stores/`.

#### FE-M02. Player edge cases & timer/error-handling gaps
- **Evidence:**
  - `frontend/src/stores/player.ts:192-195`: `hasPrevious` returns `currentTime.value > 0` when shuffle is off — ignoring whether a previous track exists in the queue when `currentTime === 0`.
  - `frontend/src/stores/player.ts:95-121`: Duplicate UUID generator (`playSessionId` IIFE + `newUuid()`) using `Math.random()` fallback even though `uuid` (`uuidv4`) is already a dependency.
  - `frontend/src/stores/player.ts:146, 175`: `.catch(() => {})` silently swallows analytics/play-history failures.
  - `frontend/src/services/player/audio-engine.ts:127-149`: `fadeTo()` creates an untracked `setTimeout(resolve, duration * 1000)` with no cancellation on `dispose()` or overlapping fades.
  - `frontend/src/services/player/audio-engine.ts:190-198`: `play(src)` resets `this.audio.currentTime = 0` when invoked with the currently loaded `src`, which restarts a paused track if a caller accidentally passes `src`.
  - Multiple audio instances exist (`audio-engine.ts:80`, `preload-manager.ts:22`, `AdminAudioPreview.vue:62`, `<audio>` in `TrackFormDialog.vue:1855`).
- **Impact:** Subtle UX bugs (disabled Previous button at `0:00`, accidental restarts, overlapping admin preview + main player audio) and lost observability on play tracking failures.
- **Recommended improvement:** Fix `hasPrevious` to check `_currentTrackIndex.value > 0 || currentTime.value > 0`; reuse `uuidv4()`; track/clear fade timeouts; coordinate audio focus between admin preview and main player.

#### FE-M03. Non-reactive `computed()` in `user-auth.ts` (`otpSecondsRemaining`) & dead code
- **Evidence:** `frontend/src/stores/user-auth.ts:135-141` (`otpSecondsRemaining` reads `Date.now()` inside `computed()`; `_otpIsUsernameStep` is unused).
- **Impact:** `otpSecondsRemaining` does not update automatically as time passes unless another reactive ref changes.
- **Recommended improvement:** Drive the OTP countdown from an explicit reactive `ref` updated by the existing interval timer (and remove `_otpIsUsernameStep`).

#### FE-M04. Mixed Persian/English UI strings and hardcoded `'Music App'` title
- **Evidence:**
  - `frontend/src/router/middleware/auth-guard.ts:31-35, 51-55` (English toasts: `"Access denied"`, `"This area is for administrators only"`).
  - `frontend/src/plugins/client/request-factory.ts:121, 224` (hardcoded Persian strings instead of `vue-i18n` keys).
  - `frontend/src/router/index.ts:41, 47` (hardcoded `'Music App'` fallback title and English screen-reader announcement `"Navigated to ${title}"`).
- **Impact:** Inconsistent bilingual UX and broken localization when users toggle between `fa` and `en`.
- **Recommended improvement:** Route all toast, error, page-title, and screen-reader announcer strings through `vue-i18n`.

#### FE-M05. `@playwright/test` listed in runtime `dependencies` instead of `devDependencies`
- **Evidence:** `frontend/package.json:35`: `"@playwright/test": "^1.65.1"` under `"dependencies"`.
- **Impact:** Inflates production install footprint and triggers unnecessary audit noise on prod-only dependency scans.
- **Recommended improvement:** Move `@playwright/test` to `devDependencies`.

#### FE-M06. Thin component-level test coverage (only 2 component tests)
- **Evidence:** `frontend/src/tests/` has 21 unit test files total, of which only **2** are component tests (`components/auth/OTPStep.test.vue`, `components/auth/PhoneStep.test.vue`). `tests/e2e/` has 6 Playwright specs (mostly auth + playback queue + upload cover).
- **Impact:** Core UI flows (`FullscreenPlayer`, `PageLibrary`, `PageSearch`, `TrackFormDialog`, playlist CRUD, admin moderation) have no component test coverage.
- **Recommended improvement:** Add Vitest component tests for player controls, queue interactions, search overlay, and auth/error states, plus an axe-core E2E a11y check in Playwright.

---

### Low Findings

#### FE-L01. `59` `console.*` calls remaining in `frontend/src/`
- **Evidence:** `grep -rn "console\." frontend/src/ --include="*.ts" --include="*.vue" | wc -l` = `59`.
- **Impact:** Noisy browser console in production and potential leakage of debug context.
- **Recommended improvement:** Guard debug logs behind `import.meta.env.DEV` or use a tiny logger utility.

#### FE-L02. Uncancelled focus `setTimeout` on rapid route transitions
- **Evidence:** `frontend/src/router/index.ts:53-59` runs `setTimeout(() => main.removeAttribute('tabindex'), 100)` inside `requestAnimationFrame` without clearing the prior timer.
- **Impact:** Minor race during rapid navigation that can remove `tabindex` early on the newly focused `#main-content`.
- **Recommended improvement:** Store and clear the timer ID before scheduling a new one.

---

## 3. Domain-by-Domain Verification Notes

| Area | Verified Status |
|---|---|
| **API Client & Refresh** | `request-factory.ts` handles multipart `FormData` cleanly, queues concurrent 401 requests during refresh, and validates responses with Zod. Primary flaws: `403` forces logout (`FE-C01`), `1500` ms default timeout (`FE-H02`). |
| **WebSockets & Realtime** | `src/services/socket/client.ts` uses single-use tickets, exponential backoff with jitter, and **cleanly degrades to 5s REST polling on `*.vercel.app`** so users aren't spammed with WS failures. |
| **Accessibility & Motion** | Positive: `prefers-reduced-motion` appears **99 times** in `frontend/src/`, and `router/index.ts` updates `#route-announcer` and restores focus to `#main-content`. Needs i18n on announcer strings (`FE-M04`). |
| **PWA / Caching** | `vite.config.ts` restricts Workbox runtime caching to public catalog/lyrics endpoints and excludes auth/private APIs and audio streams — good security posture. |
| **Unverified Live Checks** | Live Lighthouse/CWV scores, real mobile Safari/iOS WebAudio quirks, and deployed Vercel `VITE_*` env values were not measured in this read-only static audit. |

---

## 4. Top 10 Frontend Priorities

1. **[FE-C01]** Stop forcing full logout/redirect on arbitrary HTTP `403 Forbidden` responses in `request-factory.ts:116-129`.
2. **[FE-C02]** Consolidate token storage — stop duplicating `access_token`/`refresh_token` in both `localStorage` and JS-readable cookies (`user-auth.ts:152-176`).
3. **[FE-H02]** Raise default Axios timeout in `src/plugins/client/client.ts:4` from `1500` ms to `15000–30000` ms.
4. **[FE-H01]** Break up the `1.7 MB` `index-*.js` bundle with acyclic `manualChunks` and lazy-loaded heavy components.
5. **[FE-H03]** Cache `getMyAccess()` permissions in `auth-guard.ts:47-61` and stop redirecting to login on transient network/500 errors.
6. **[FE-H05]** Add `frontend/.github/workflows/ci.yml`, resolve the 2 unpushed Android commits, and audit tracked `.env.android`/`.env.vercel`.
7. **[FE-H04]** Decompose the largest god-components (`TrackFormDialog.vue`, `PageLibrary.vue`, `PageUserProfile.vue`, `FullscreenPlayer.vue`, `PageGenreOnboarding.vue`).
8. **[FE-M02]** Fix `player.ts` (`hasPrevious`, duplicate `newUuid`, swallowed `.catch` errors), `audio-engine.ts` (`fadeTo` timer cleanup, `play(src)` restart), and coordinate admin preview audio focus.
9. **[FE-M01 / FE-M05]** Move `@playwright/test` to `devDependencies`, ratchet `--max-warnings` down from `1000`, and burn down the `171` `any` usages.
10. **[FE-M04 / FE-M06]** Route hardcoded Persian/English strings and route announcer through `vue-i18n`, and expand component tests beyond the current 2 files.
