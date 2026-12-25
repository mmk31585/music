# MUSE — Design Tokens Specification (`Direction A: Tehran After Dark`)

> **Date:** 2026-12-25  
> **Working Baseline:** Direction A ("Tehran After Dark") — maps **1:1** onto the existing Tailwind v4 `@theme` / `@theme inline` token layer in `frontend/src/assets/css/main.css`. No duplicate token system introduced.  
> **Theme Scope:** Dark theme is the **Closed Beta default**; light-theme overrides stay supported via existing `.app-dark` scoping without blocking MVP.

---

## 1. Naming Convention

```
--{category}-{role}[-{variant|state}]
```
- **Primitives** (internal palette values, never used directly in components): `--p-*` (brand turquoise), `--a-*` (warm amber), `--s-*` (slate/obsidian neutrals).
- **Semantics** (consumed by components & Tailwind `@theme inline`): `--surface-*`, `--text-*`, `--border-*`, `--accent-*`, `--danger`/`--warning`/`--success`/`--info`.
- **Layout / Motion:** `--space-*`, `--radius-*`, `--shadow-*`, `--duration-*`, `--ease-*`, `--z-*`.

---

## 2. Color Tokens (Mapped to `main.css`)

### 2.1 Brand & Accent Colors *(Replaces Spotify-like `#10b981` emerald)*

| Token | Value (Dark Default) | Previous (`main.css`) | Usage |
|---|---|---|---|
| `--accent` (`--p-400`/`500`) | `#2DD4BF` | `#10b981` | Primary play buttons, active nav, progress bar fill, focus accents |
| `--accent-hover` | `#5EEAD4` | `#34d399` | Hover state on primary buttons/links |
| `--accent-active` | `#14B8A6` | `#059669` | Pressed/active state |
| `--accent-text` | `#042F2E` | `#000000` | Ink placed on solid `--accent` buttons (crisp dark teal-black) |
| `--accent-subtle` | `color-mix(in oklch, #2DD4BF 12%, transparent)` | `12% #10b981` | Active chips, subtle row highlight |
| `--accent-glow` | `color-mix(in oklch, #2DD4BF 22%, transparent)` | `24% #10b981` | Restrained player/hero ambient ring |
| `--accent-warm` *(new)* | `#F59E0B` | *(none)* | Sparse editorial highlights: active lyric word, cultural curation badges |
| `--accent-warm-subtle` *(new)* | `rgba(245, 158, 11, 0.14)` | *(none)* | Soft warm badge background |

### 2.2 Background & Surface Colors *(Preserved from `main.css`)*

| Token | Value | Usage |
|---|---|---|
| `--surface-0` / `--bg-base` | `#07080b` | App canvas background |
| `--surface-sidebar` | `#0a0b10` | Desktop navigation sidebar |
| `--surface-1` / `--surface-raised` | `#0d0f14` | Primary cards, main containers |
| `--surface-2` / `--surface-overlay` | `#13151d` | Inputs, secondary cards, mini-player base |
| `--surface-3` | `#191c26` | Hover chips, segmented controls |
| `--surface-4` | `#202430` | Active controls, elevated buttons |
| `--surface-popover` | `#171a24` | Dropdowns, menus, tooltips |
| `--surface-dialog` | `#141720` | Modals, sheets |
| `--surface-hover` | `rgba(255, 255, 255, 0.05)` | Row/card hover overlay |
| `--surface-active` | `rgba(255, 255, 255, 0.09)` | Pressed surface overlay |

### 2.3 Text Colors *(Tightened for WCAG AA Readability)*

| Token | Proposed Value | Previous (`main.css`) | Contrast Intent |
|---|---|---|---|
| `--text-primary` | `rgba(255, 255, 255, 0.94)` | `0.94` | Titles, body, primary controls |
| `--text-secondary` | `rgba(255, 255, 255, 0.72)` | `0.66` | Artist names, subtitles, inactive nav |
| `--text-tertiary` | `rgba(255, 255, 255, 0.58)` | `0.46` *(low)* | Metadata, timestamps, durations |
| `--text-muted` | `rgba(255, 255, 255, 0.50)` | `0.32` *(too low)* | Placeholders, disabled labels *(verify AA live)* |
| `--text-inverse` | `#07080b` | `var(--surface-0)` | Light pills/badges |

### 2.4 Border & Focus Tokens

| Token | Value | Usage |
|---|---|---|
| `--border-subtle` | `rgba(255, 255, 255, 0.065)` | Dividers, resting card edges |
| `--border-default` | `rgba(255, 255, 255, 0.11)` | Inputs, outlined buttons |
| `--border-strong` | `rgba(255, 255, 255, 0.18)` | Hover/active borders |
| `--focus-ring` *(new)* | `0 0 0 2px #07080b, 0 0 0 4px #2DD4BF` | Accessible `:focus-visible` ring (replaces naked `outline-none`) |

### 2.5 Semantic Status Colors

| Role | Base | Subtle BG | Usage |
|---|---|---|---|
| `--danger` | `#F87171` / `#EF4444` | `rgba(239,68,68,0.12)` | Errors, destructive actions, playback fail |
| `--warning` | `#FBBF24` | `rgba(251,191,36,0.12)` | Rate-limit warnings, offline banner |
| `--success` | `#34D399` | `rgba(52,211,153,0.12)` | Saved/liked confirmation, upload success |
| `--info` | `#60A5FA` | `rgba(96,165,250,0.12)` | Informational notices |

---

## 3. Typography Tokens

- `--font-body`: Self-hosted Persian primary (`Vazirmatn` or `IRANYekanWeb` — single canonical choice, no Google Fonts blocking).
- `--font-display`: Same canonical Persian family at bold/semibold (or optional editorial serif for Fullscreen Lyrics only in P1).
- `--font-ui`: Same family with `font-variant-numeric: tabular-nums` for timers, durations, queue indices, OTP inputs.

| Token | Size | Weight | Line Height (FA / EN) | Role |
|---|---|---|---|---|
| `--text-xs` | `0.75rem` (12px) | `400–500` | `1.5` / `1.4` | Badges, timestamps, legal microcopy |
| `--text-sm` | `0.8125rem` (13px) | `400–500` | `1.6` / `1.45` | Metadata, secondary row text |
| `--text-base` | `0.9375rem` (15px) | `400–500` | `1.7` / `1.5` | Body text, track titles in rows |
| `--text-lg` | `1.0625rem` (17px) | `600` | `1.55` / `1.4` | Card titles, dialog headers |
| `--text-xl` | `1.25rem` (20px) | `700` | `1.45` / `1.3` | Section headings |
| `--text-2xl` | `1.5rem` (24px) | `700` | `1.35` / `1.25` | Page headings |
| `--text-3xl` | `1.875rem` (30px) | `700` | `1.3` / `1.2` | Artist/Album hero title |
| `--text-lyrics-active` | `1.5rem` (24px) | `700` | `1.85` / `1.45` | Active synced Persian lyric line |

---

## 4. Spacing, Radius, Elevation & Z-Index

- **Spacing Scale (`4px` base — preserved):** `--space-1` (`4px`), `--space-2` (`8px`), `--space-3` (`12px`), `--space-4` (`16px`), `--space-5` (`20px`), `--space-6` (`24px`), `--space-8` (`32px`), `--space-10` (`40px`), `--space-12` (`48px`), `--space-16` (`64px`).
- **Border Radius:** `--radius-xs` (`4px`), `--radius-sm` (`6px`), `--radius-md` (`10px`, inputs/menus), `--radius-lg` (`14px`, cards/artwork), `--radius-xl` (`20px`, dialogs/sheets), `--radius-full` (`9999px`, avatars/pills/play buttons).
- **Elevation & Shadows:** Prefer `--surface-1..4` + `--inner-highlight: inset 0 1px 0 rgba(255,255,255,0.06)` over heavy drop shadows; reserve `--shadow-lg` / `--shadow-xl` strictly for floating player, popovers, and modals.
- **Z-Index Scale (`main.css` preserved):** `--z-base: 0`, `--z-player: 900`, `--z-dropdown: 1000`, `--z-sticky: 1020`, `--z-overlay: 1040`, `--z-modal: 1060`, `--z-popover: 1080`, `--z-tooltip: 1100`, `--z-toast: 1200`.

---

## 5. Breakpoints & Motion Tokens

| Breakpoint | Width | Primary Layout |
|---|---|---|
| Mobile (`< sm`) | `< 640px` | Single column, bottom nav + docked mini-player |
| Tablet (`sm–lg`) | `640px – 1023px` | 2–3 column grids, compact sidebar or bottom nav |
| Desktop (`lg–xl`) | `1024px – 1439px` | Fixed sidebar (`240px`) + fluid content + bottom player bar |
| Large (`>= xl`) | `>= 1440px` | Max content container (`1360px`–`1440px`) with balanced gutters |

- **Motion Durations:** `--duration-fast: 120ms` (hover/active), `--duration-normal: 200ms` (chips/tabs/focus), `--duration-slow: 320ms` (drawers/modals/sheets).
- **Easing:** `--ease-smooth: cubic-bezier(0.4, 0, 0.2, 1)`, `--ease-out-expo: cubic-bezier(0.16, 1, 0.3, 1)`.
- **Hard Rule:** Animate **only** `transform`, `opacity`, `color`, `background-color`, `border-color` — **never `transition: all` / `transition-all`**. Wrap non-essential motion in `@media (prefers-reduced-motion: no-preference)`.
