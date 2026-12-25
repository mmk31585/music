# MUSE — Core Component Specifications

> **Date:** 2026-12-25  
> **Rule:** Reuse and refine **existing** Vue components in `frontend/src/components/` rather than creating parallel duplicates. Every interactive element must use `:focus-visible` with `--focus-ring` and meet `44×44px` minimum touch targets on mobile.

---

## 1. Navigation Components

| Component | Purpose & Anatomy | Variants / States | Responsive & A11y |
|---|---|---|---|
| **Sidebar** | Desktop persistent nav: brand mark + 3 core links (**Home, Search, Library**) + user playlists shortcut + collapsed secondary menu. | Expanded (`240px`) / Compact (`72px`); Default, Hover, Active (`--accent-subtle` + turquoise icon/bar), Focus. | Hidden on `< lg` (replaced by Bottom Nav). `<nav aria-label="...">`, `aria-current="page"`. |
| **Header / Topbar** | Contextual bar: back/forward history, compact Search trigger (or page title), locale toggle, user avatar/auth CTA. | Transparent-over-hero / Solid frosted on scroll. | Sticky top; single-line height (`56–64px`); logical `start`/`end` spacing. |
| **Bottom Navigation** | Mobile primary nav: **Home, Search, Library** (3 items max, calm & reachable by thumb). | Active, Inactive, Focus. | Visible only `< lg`; respects `env(safe-area-inset-bottom)`; stacked cleanly **below** docked Mini Player. |
| **Navigation Tabs** | In-page section switching (e.g., Library: Liked / Playlists / History; Search: All / Tracks / Artists / Albums). | Underline / Pill; Default, Active, Disabled, Focus. | Horizontal scroll on narrow viewports; `role="tablist"`, arrow-key roving focus. |

---

## 2. Music Components

| Component | Purpose & Anatomy | Variants / States | Responsive & A11y |
|---|---|---|---|
| **Music Artwork** | Consistent cover display (`1:1` square, `radius-lg` on cards, `radius-sm` in rows) with crisp fallback placeholder. | `xs (40px)`, `sm (48px)`, `md (160px+)`, `lg (hero)`; Loading shimmer, Loaded, Broken-fallback. | Explicit `width`/`height` (prevents CLS); `loading="lazy"` below fold; `alt` with track/album title. |
| **Track Row** | Dense list item: index/equalizer → artwork → title + artist (truncated) → album (desktop) → duration (`tabular-nums`) → Like + More (`⋯`). | Compact / Default / Queue; Idle, Hover, Playing (`--accent` title + animated equalizer), Buffering, Unavailable/Disabled, Selected. | Desktop shows album & extra actions; Mobile keeps artwork + title/artist + `⋯` menu (`>= 44px` row height). Keyboard Enter plays, button labels explicit. |
| **Track / Album / Playlist Card** | Discovery tile: square artwork + floating play button (`--accent`, bottom-end) + title (1–2 lines) + subtitle (1 line). | Standard / Hero-featured; Idle, Hover (reveal play button), Playing (pin pause button), Loading skeleton. | 2 cols mobile → 3–4 tablet → 5–6 desktop. Never trap play button inside hover-only on touch devices. |
| **Artist Card** | Circular portrait (`radius-full`) + centered artist name + subtle label. | Idle, Hover, Focus, Skeleton. | Same responsive grid rhythm as Album Card; clickable link with clear focus ring. |
| **Mini Player** | Persistent playback strip: artwork → title/artist → Play/Pause + Next (+ Like & Volume on desktop) → thin `--accent` progress bar. | Desktop bar (`72px` bottom) / Mobile docked pill (`56px` above Bottom Nav); Idle, Playing, Buffering, Error (inline retry). | Swipe/tap opens Full Player on mobile; `role="region" aria-label="..."`; never overlaps primary buttons. |
| **Full Player** *(consolidates `FullscreenPlayer`)* | Immersive listening view: artwork-tinted ambient backdrop → large cover → metadata → scrubber → controls (Shuffle / Prev / Play / Next / Repeat) → Mode tabs (**Lyrics / Queue**). | Artwork mode / Lyrics mode / Queue mode; Playing, Paused, Buffering, Error. | Desktop: 2-column split (artwork left, lyrics/queue right); Mobile: vertical sheet with swipe-down close. Trap focus & `Esc` to close; `Space` toggles play. |
| **Queue Item** | Reorderable track row inside Queue panel: drag handle + artwork + title/artist + remove action. | Current / Upcoming / Played; Dragging, Focus. | Keyboard-accessible move/remove buttons alongside drag handle. |
| **Unified Lyrics View** *(consolidates 3 existing components)* | Single lyrics experience supporting Plain, Synced, and Karaoke modes with generous Persian line-height (`1.85`). | Plain / Synced / Karaoke; Loading, Available, Empty (graceful fallback message). | Active line highlighted in `--accent`/`--accent-warm`; tap line seeks audio; respects `prefers-reduced-motion`. |

---

## 3. Interface Components

| Component | Variants / Key States | Rules & Accessibility |
|---|---|---|
| **Button** | `primary` (`--accent` fill, `#042F2E` text), `secondary` (`--surface-3` + border), `ghost` (transparent), `danger` (`--danger`), `icon` (square/round). Sizes: `sm (32px)`, `md (40px)`, `lg (44–48px)`. | Loading spinner preserves width; disabled uses `aria-disabled`/opacity; icon-only buttons **must** have `aria-label`. |
| **Input / Search Field** | Default, Hover, Focused (`--focus-ring`), Invalid (`--danger` border + inline hint), Disabled. | Clear button (`aria-label`), `dir="auto"` for mixed Persian/English queries, debounce search (`250–300ms`). |
| **Dropdown / Menu** | `--surface-popover`, `--radius-md`, `--shadow-lg`, `1px` border. | Keyboard nav (`Up`/`Down`/`Enter`/`Esc`), focus return to trigger on close. |
| **Dialog / Modal** | Centered (desktop) / Bottom sheet (mobile), `--surface-dialog`, `--radius-xl`. | Focus trap, `Esc` dismiss, destructive confirm uses explicit verb ("Delete playlist", not "OK"). |
| **Toast** | `success`, `info`, `warning`, `error`; max 3 stacked, auto-dismiss except persistent errors. | `aria-live="polite"` (or `assertive` for critical errors); localized via `vue-i18n`. |
| **Tooltip** | Short non-essential label on desktop hover/focus; never put critical info only in tooltips. | Delay `300ms`, dismiss on `Esc`. |
| **Skeleton** | Subtle `--shimmer-sheen` matching exact final geometry (card, row, hero). | Static pulse/flat tint under `prefers-reduced-motion`. |
| **Empty State** | Icon + clear title + 1-sentence reason + **1 primary recovery CTA** (e.g., "Explore Home", "Create Playlist"). | Use across Library, Playlists, Search zero-result, History, Queue, Lyrics. |
| **Error State** | Inline banner/card with plain localized explanation + **Retry** button. | Never force logout on transient API errors or `403` permission denials. |
