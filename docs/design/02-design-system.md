# MUSE — Phase 3.2: Complete Design System (`Direction A: Tehran After Dark`)

> **Date:** 2026-12-25  
> **Working Baseline:** Direction A ("Tehran After Dark") from `docs/design/01-design-direction.md` (pending final human confirmation of direction & canonical Persian font).  
> **Companion Specs:**  
> - [tokens.md](./tokens.md) — complete color, typography, spacing, radius, elevation, breakpoint, and motion tokens mapped to `frontend/src/assets/css/main.css`.  
> - [components.md](./components.md) — anatomy, variants, states, responsive behavior, and a11y specs for Navigation, Music, and Interface components.  
> **Restriction:** Documentation only — **no application source code modified**.

---

## 1. Architecture & Mapping to Existing Codebase

MUSE **already has** a clean Tailwind v4 semantic token architecture in `frontend/src/assets/css/main.css` (`@theme` + `@theme inline`) and PrimeVue 4 theme integration (`src/utils/prime/`). We **do not** introduce a second CSS framework or duplicate component library:

| Existing Repo Asset | Design-System Role | Planned Adjustment (Phase 4+) |
|---|---|---|
| `frontend/src/assets/css/main.css` | Single source of truth for CSS variables & Tailwind utilities | Swap default `--accent` `#10b981` → `#2DD4BF`; add `--accent-warm: #F59E0B` & `--focus-ring`; raise `--text-secondary`/`--text-tertiary`/`--text-muted` alpha |
| `frontend/src/assets/css/fonts.css` | Typography loading | Consolidate to one self-hosted Persian font family (no Google Fonts runtime stalls in Iran) |
| `frontend/src/components/music/player/` (28 files) | Player UI layer | Gradually consolidate overlapping lyrics (`LyricsDisplay`, `SyncedLyrics`, `KaraokeLyrics`) & player wrappers into the canonical specs in [components.md](./components.md) |
| `frontend/src/components/common/` | Reusable primitives | Align Button, Input, Dialog, Skeleton, EmptyState, ErrorState to variant/state tokens |

---

## 2. Typography & RTL/LTR System

- **Direction:** Driven dynamically by active `vue-i18n` locale (`dir="rtl"` for `fa`, `dir="ltr"` for `en`) on the document root — **never hardcoded** on individual pages like `PageHome.vue:3`.
- **Mixed-Script Handling:** Track titles, artist names, and search inputs use `dir="auto"` and logical CSS properties (`ps-*`, `pe-*`, `ms-*`, `me-*`, `text-start`, `text-end`, `inset-inline-end-*`) so English track names inside a Persian UI never scramble punctuation.
- **Numerals:** Durations, timestamps (`02:41`), queue positions, and OTP fields always use `font-variant-numeric: tabular-nums`.
- **Lyrics Scale:** Generous line-height (`1.85` for Persian) and comfortable reading width (`max-w-[34ch]`–`40ch` centered or split-pane) so poetry breathes.

---

## 3. Interaction & Motion System

| State | Visual Treatment | Motion Rule |
|---|---|---|
| **Hover** *(pointer devices only)* | `--surface-hover` overlay; cards reveal Play button | `120ms` `opacity` / `transform` / `background-color` |
| **Focus (`:focus-visible`)** | Crisp `--focus-ring` (`2px` canvas gap + `2px` `#2DD4BF`) | Instant (no fade-in delay) |
| **Active / Pressed** | `--surface-active` + subtle `scale(0.97)` on buttons | `100ms` `transform` |
| **Selected / Playing** | `--accent-subtle` background + `--accent` title + equalizer | Smooth subtle transition |
| **Disabled** | `opacity: 0.45`, `cursor: not-allowed`, `aria-disabled="true"` | None |
| **Loading** | Geometry-matched Skeleton (`--shimmer-sheen`) or button spinner | Disabled under `prefers-reduced-motion` |
| **Error** | `--danger` border/icon + plain localized message + **Retry** | None |
| **Success** | `--success` icon/toast or brief heart pop animation | Suppressed under `prefers-reduced-motion` |

**Hard Guardrail:** Zero `transition: all` / `transition-all` in new or refactored components (current codebase has `65` occurrences to burn down).

---

## 4. Responsive System (Purpose-Built, Not Shrunk Desktop)

| Tier | Layout Shell | Player Chrome | Discovery Grid |
|---|---|---|---|
| **Mobile (`< 640px`)** | Topbar + single column + 3-item **Bottom Nav** (`safe-area-inset-bottom`) | Docked compact **Mini Player** above Bottom Nav; tap opens Full Player sheet | 2-column card grid; compact track rows (artwork, title/artist, `⋯`) |
| **Tablet (`640–1023px`)** | Topbar + optional collapsed rail/bottom nav | Floating bottom Mini Player | 3–4 column grid |
| **Desktop (`1024–1439px`)** | `240px` fixed **Sidebar** + fluid content + Topbar | Full `72px` bottom player bar (controls + scrubber + volume + queue/lyrics toggles) | 4–5 column grid; full track rows with album & duration |
| **Large (`>= 1440px`)** | `240px` Sidebar + centered max-width container (`1440px`) | Same full bar with balanced inner width | 5–6 column grid |

---

## 5. Accessibility Checklist (WCAG AA Baseline)

- **Keyboard:** Full Tab/Shift+Tab traversal; `Enter`/`Space` activates controls; `Esc` closes modals/sheets/Full Player; `Space` toggles play (when not focused inside an input).
- **Focus Visibility:** Replace unguarded `outline: none` / `outline-none` (`186` occurrences in repo) with `--focus-ring` on `:focus-visible`.
- **Contrast:** Re-verify upgraded `--text-secondary` (`0.72`), `--text-tertiary` (`0.58`), and `--text-muted` (`0.50`) against `#0d0f14` / `#13151d` in Chrome DevTools / axe-core live.
- **Semantics & Screen Readers:** `<nav>`, `<main id="main-content">`, `role="tablist"`, `aria-label` on all icon-only buttons, localized `#route-announcer` announcements, `aria-live="polite"` toasts.
- **Touch Targets:** Minimum `44×44px` hit area on mobile player controls, nav tabs, and row action menus.
- **Reduced Motion:** All animations and shimmer sweeps respect `prefers-reduced-motion: reduce`.

---

## 6. Implementation Readiness Summary

The design system is **implementation-ready** with:
1. Complete token spec mapped directly onto `frontend/src/assets/css/main.css` ([tokens.md](./tokens.md)).
2. Complete Navigation, Music, and Interface component specs reusing existing modules ([components.md](./components.md)).
3. Clear RTL/LTR, responsive, motion, and WCAG AA accessibility contracts.

**Before touching CSS/UI code:** Confirm Direction A (`#2DD4BF` turquoise + `#F59E0B` amber) and pick the single self-hosted Persian font (`Vazirmatn` vs `IRANYekanWeb`).
