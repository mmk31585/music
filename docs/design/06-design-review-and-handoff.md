# MUSE — Phase 3.6: Design Review & Engineering Handoff

> **Date:** 2026-12-25  
> **Reviewed:** `docs/design/01-design-direction.md` through `05-screen-specifications.md`, `tokens.md`, `components.md`, Phase 2 PRD (`04-muse-mvp-prd.md`), and Phase 1 final audit (`06-final-audit-and-roadmap.md`).  
> **Approval Honesty Note:** No application code was modified and **no visual design approvals are invented**. Direction A ("Tehran After Dark") and the canonical Persian font choice (`Vazirmatn` vs bundled `IRANYekanWeb`) remain **recommended baselines pending explicit human sign-off** before Phase 4 UI implementation begins.

---

## 1. Consistency Review

| Dimension | Status | Verified Finding / Remaining Conflict |
|---|---|---|
| **Visual & Tokens** | Consistent | `tokens.md` maps 1:1 onto existing `frontend/src/assets/css/main.css` (`#07080b`–`#202430` obsidian + proposed `#2DD4BF` turquoise / `#F59E0B` amber). |
| **Typography** | **1 open conflict** | `fonts.css` bundles local `IRANYekanWeb` woff2 while comments cite `Vazirmatn` + Google Fonts. Must pick **one** self-hosted Persian family before implementation. |
| **Navigation & IA** | Consistent | Primary nav locked at 3 items (**Home, Search, Library**) matching existing Vue Router paths (`/`, `/search`, `/library`). Secondary beta pages deferred behind flags. |
| **User Flows ↔ Screens** | Consistent | All 15 MVP flows (`04-core-user-flows.md`) map cleanly to the 16 screens (`05-screen-specifications.md`). |
| **Responsive & RTL** | Consistent | Mobile docked Mini Player sits above Bottom Nav (`safe-area-inset-bottom`); dynamic `dir` replaces hardcoded `dir="rtl"` on `PageHome.vue:3`. |
| **Accessibility** | Consistent | `--focus-ring`, `44×44px` mobile hit targets, `prefers-reduced-motion`, `aria-live="polite"`, and localized `#route-announcer` are defined uniformly. |

---

## 2. P0 Product Coverage Check (`FR-01`–`FR-10`)

| PRD Req | Feature | Screen / Component | Flow Spec | States Defined | Coverage |
|---|---|---|---|---|---|
| `FR-01` | Phone+OTP Auth & Sessions | `/auth` (`AuthPage`, `PhoneStep`, `OTPStep`) | Flows 1–2, 4 | Load / Error / Success | **Complete** |
| `FR-02` | Reliable Playback & Controls | Mini Player, Full Player (`audio-engine.ts`, `player.ts`) | Flows 7, 9, 10 | Idle / Load / Play / Buffer / Error | **Complete** |
| `FR-03` | Queue Management | `QueuePanel` / `QueueItem` | Flow 8 | Empty / Active / Drag | **Complete** |
| `FR-04` | Home Discovery | `/` (`PageHome.vue`) | Flow 5 | Skeleton / Collapse / Error | **Complete** |
| `FR-05` | Unified Persian/English Search | `/search` (`PageSearch.vue`) | Flow 6 | Empty / Load / 0-Result / Error | **Complete** |
| `FR-06` | Track / Artist / Album Pages | `/track/:id`, `/album/:id`, `/artist/:id` | Flows 13–14 | Skeleton / 404 / Ready | **Complete** |
| `FR-07` | Library (Likes & History) | `/library` (`PageLibrary.vue`) | Flow 11 | Skeleton / Empty / Error / Undo | **Complete** |
| `FR-08` | Solo Playlists (CRUD) | `/library`, `/playlist/:id` | Flow 12 | Skeleton / Empty / Error / Confirm | **Complete** |
| `FR-09` | Invite-Gated Uploads | `/upload` *(beta supply)* | — *(needs `MUSE-01` backend fix first)* | Existing admin/upload UI | **Partial** *(add upload UX spec only if changed)* |
| `FR-10` | Core Admin Management | `/admin/*` | — *(out of listener UI scope)* | Existing `LayoutAdmin` | **Partial** *(security/redirect fixes only)* |

---

## 3. Technical Feasibility & Reuse Map

- **Reuse directly (no rewrite):** `frontend/src/assets/css/main.css` Tailwind v4 `@theme` layer, `PageHome.vue` structure, PrimeVue 4 primitives, `useHome`, `queue-manager.ts`, `socket/client.ts` (polling fallback), Workbox PWA config.
- **Improve in place (small surgical edits):** `request-factory.ts` (`403` fix), `plugins/client/client.ts` (timeout), `auth-guard.ts` (cached perms + error UI), `stores/player.ts` (`hasPrevious`), `audio-engine.ts` (`play(src)` & `fadeTo` timer), `stores/user-auth.ts` (reactive OTP countdown), `PageHome.vue` (dynamic `dir`, remove `transition-all`), `vite.config.ts` (code splitting).
- **Consolidate gradually (P1/P2 — don't block Beta):** `PageSearch.vue` + `SearchOverlay.vue`, 3 lyrics components → 1 `LyricsView`, delete orphaned `PagePlaylists`/`PageRecentlyPlayed`/`PageBrowse` and unused `pages/app/home/`.
- **Backend / Contract Gaps:** Public Open Graph share-preview endpoint (for Telegram/Instagram link cards) is **not implemented** (P1). All other MVP screen endpoints exist in `backend/internal/app/routes.go`.

---

## 4. Design Debt Identified

1. **Duplicate components:** 2 parallel home-section dirs, 2 huge search UIs, 3 lyrics components, 28 player files.
2. **Orphaned pages:** `PagePlaylists.vue`, `PageRecentlyPlayed.vue`, `PageBrowse.vue` (0 refs).
3. **A11y / motion debt:** `186` `outline-none` / `outline: none` and `65` `transition-all` / `transition: all` occurrences across `frontend/src/`.
4. **i18n debt:** Hardcoded `dir="rtl"` (`PageHome.vue:3`), English route titles/announcer, mixed Persian/English toast errors.
5. **Empty-state debt:** Only `17` `EmptyState` usages vs `73` `Skeleton` usages across `50` app pages.

---

## 5. Engineering Handoff Backlog (Implementation-Ready)

| Task ID | Screen / Component | Design Ref | Required Behavior & Responsive Req | Deps | Acceptance Criteria | Order |
|---|---|---|---|---|---|---|
| **DES-01** | `main.css` + `fonts.css` | `tokens.md` | Swap `#10b981` → `#2DD4BF`, add `--accent-warm`, `--focus-ring`, raise muted text alphas; single self-hosted Persian font | Human approval of font & Direction A | Dark surfaces intact; no Google Fonts blocking; crisp `--focus-ring` | **1** |
| **DES-02** | `request-factory.ts` + `auth-guard.ts` | `04-core-user-flows.md` §2 | Standard `403` keeps user signed in; transient `getMyAccess()` error shows Retry UI | None | Automated test proves `403` preserves auth state | **1** |
| **DES-03** | `client.ts` + `stores/player.ts` + `audio-engine.ts` | `04-core-user-flows.md` §5 | Axios timeout `>=15s`; `hasPrevious` at `0:00`; `play(src)` keeps `currentTime` on resume; clear `fadeTo` timer; inline Retry/Next | None | Unit tests pass for pause/resume & previous-track logic | **1** |
| **DES-04** | `AuthPage` / `OTPStep` / `user-auth.ts` | `05-screen-specifications.md` §5.1 | Reactive OTP countdown, `autocomplete="one-time-code"`, localized errors | None | Countdown ticks every 1s; mobile keyboard shows numeric pad | **2** |
| **DES-05** | `LayoutMusicApp` / Nav shell | `03-information-architecture.md` | Primary nav trimmed to **Home, Search, Library**; Bottom Nav + docked `56px` Mini Player on `<640px` (`safe-area-inset-bottom`) | None | Zero overlap between Mini Player, Bottom Nav & page CTAs | **2** |
| **DES-06** | `PageHome.vue` | `05-screen-specifications.md` §5.3 | Remove hardcoded `dir="rtl"`; replace `transition-all`; keep empty sections collapsed | DES-01 | Switching to `en` flips to LTR cleanly | **2** |
| **DES-07** | `router/index.ts` & `routes/app.ts` | `03-information-architecture.md` | Localize document titles & `#route-announcer`; clear focus `setTimeout` | None | `fa` announces in Persian, `en` in English | **3** |
| **DES-08** | Core `EmptyState` & `ErrorState` rollout | `components.md` §3 | Add actionable empty/retry states to Library, Playlists, Search zero-result, Queue | None | Zero blank dead-end lists | **3** |
| **DES-09** | `:focus-visible` & `transition-all` sweep | `02-design-system.md` §3, §5 | Replace naked `outline-none` on interactive controls & `transition-all` on core MVP screens | DES-01 | Full keyboard tabbing visible on Home/Search/Library/Player | **3** |
| **DES-10** | `FullscreenPlayer` + Unified `LyricsView` *(P1)* | `05-screen-specifications.md` §5.7 | Consolidate 3 lyrics components into 1 with Plain/Synced/Karaoke toggle & `1.85` Persian line-height | DES-01 | Tap line seeks audio; `Esc` closes player | **4 (P1)** |
| **DES-11** | `PageSearch.vue` + `SearchOverlay.vue` *(P1)* | `05-screen-specifications.md` §5.4 | Unify shared search state/results composables; delete orphaned pages | None | Single source of search UI behavior | **4 (P1)** |
| **DES-12** | `vite.config.ts` bundle split | `06-final-audit-and-roadmap.md` | Split `1.7 MB` `index-*.js` with acyclic `manualChunks` & lazy routes | None | Main chunk meaningfully reduced; `build-only` green | **2** |

---

## 6. Final Design Approval Checklist

- [ ] Human approves **Direction A ("Tehran After Dark")** (`#2DD4BF` + `#F59E0B`)
- [ ] Human confirms **canonical self-hosted Persian font** (`Vazirmatn` vs bundled `IRANYekanWeb`)
- [ ] Human confirms **dark-mode default only** for Closed Beta
- [ ] Engineering confirms backend fixes (`MUSE-01`, `MUSE-02`, `MUSE-05`, `MUSE-09`, `MUSE-11`) run in parallel with `DES-02`–`DES-05`
- [ ] Note: **Visual Figma mockups do not exist** — verify tokens/spacing live in browser during `DES-01`/`DES-05` PR review

---

## 7. Implementation Recommendation: **CONDITIONAL GO**

- **Behavioral/UX Bug Fixes (`DES-02`, `DES-03`, `DES-04`, `DES-05`, `DES-07`, `DES-12`):** **GO immediately** — zero visual-direction dependency.
- **Visual Token Refresh (`DES-01`, `DES-06`, `DES-09`):** **Wait for human confirmation** of **Direction A + canonical Persian font** before changing `main.css` / `fonts.css`.

*Phase 4 implementation has **not** started. Waiting for human approval.*
