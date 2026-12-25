# MUSE — Phase 3.1: Design Direction & Visual Identity

> **Date:** 2026-12-25  
> **Grounded In:** `docs/product-strategy/01`–`04`, `docs/audit/04-ux-product-audit.md`, `frontend/src/assets/css/main.css`, and `frontend/src/assets/css/fonts.css`.  
> **Scope:** Design direction proposal only. **No application code modified.** Recommendations are clearly separated from approved decisions.

---

## 1. Current Visual Assessment (Verified From Code)

| Area | Current State (Verified) | Keep / Improve / Replace |
|---|---|---|
| **Surface System** | Deep obsidian with cool blue-charcoal undertone (`--surface-0: #07080b` → `#0d0f14` → `#13151d` → `#191c26` → `#202430`) + crisp `1px` `--inner-highlight` glass tokens (`main.css:275-315`). | **Keep** — genuinely refined dark foundation. |
| **Brand Accent** | Default emerald `--accent: #10b981` (`main.css:44, 326`) with `#000000` ink on `#090909` PWA shell (`vite.config.ts:41`). | **Replace** — visually reads like a Spotify clone rather than an Iranian/Persian music brand. |
| **Text Contrast** | `--text-primary: 0.94`, `--text-secondary: 0.66`, `--text-tertiary: 0.46`, `--text-muted: 0.32` white opacity (`main.css:319-323`). | **Improve** — `0.32` and `0.46` alpha risk failing WCAG AA contrast on dark cards (verify live). |
| **Typography** | `fonts.css` loads **local `IRANYekanWeb` woff2** while comments reference `Vazirmatn` + `Lexend` + `Inter` + `JetBrains Mono` from Google Fonts. | **Improve** — clarify single canonical Persian font; self-host all fonts so Google Fonts blocking in Iran never causes FOUT/stalls. |
| **Visual Language & Sprawl** | Clean `PageHome.vue` rhythm vs. 28 overlapping player components, 65 `transition-all` uses, 186 `outline-none` uses. | **Improve** — unify card/player visual grammar and restore `:focus-visible` rings. |
| **Brand Mark / Identity** | No custom distinctive visual signature beyond green accent + dark cards. | **Replace / Build** — introduce Persian editorial warmth & poetry-forward lyric presentation. |

---

## 2. Design Principles (6 Principles for MUSE)

1. **Artwork & Poetry First:** Album art and Persian lyrics carry the color and emotion; UI chrome recedes quietly behind them.
2. **Persian-Native Craft:** Typography, line-height (`1.6–1.8` for Persian script), RTL spacing, and tabular digits feel effortlessly Iranian — never like a flipped Western template.
3. **Atmospheric Calm:** Depth comes from subtle obsidian layering, crisp `1px` inner light edges, and soft artwork-derived tints — never neon glows or heavy drop shadows.
4. **Effortless Two-Tap Playback:** Every card, search row, and entity page shares one predictable play affordance and unmistakable active-track indicator.
5. **Accessible Contrast & Focus:** Every interactive element has visible `:focus-visible` styling and readable secondary text (WCAG AA target).
6. **Lightweight Motion:** Prefer fast `transform`/`opacity` micro-transitions; zero `transition-all`; always honor `prefers-reduced-motion`.

---

## 3. Three Distinct Visual Directions

### Direction A — **"Tehran After Dark" (Nocturnal Turquoise & Warm Amber)**
- **Philosophy:** Contemporary nocturnal luxury inspired by glazed Iranian turquoise (*Firoozeh*) and warm streetlamp amber against deep midnight obsidian.
- **Color Direction:** Keep existing `--surface-0` (`#07080b`)–`--surface-3` (`#191c26`); **replace emerald `#10b981`** with **Luminous Turquoise `#2DD4BF` / `#14B8A6`** (primary interactive) + **Warm Saffron/Amber `#F59E0B`** (sparingly for lyrics highlight, cultural curation, "New" badges).
- **Typography:** Self-hosted **Vazirmatn** (or `IRANYekanWeb`, finalized in Phase 3.2) for UI/body; generous `1.75` line-height in lyrics; `Inter`/tabular numerals for timestamps.
- **Component & Artwork Style:** Soft bento cards (`radius-lg: 14px`), subtle `1px` inner top highlight, artwork-extracted ambient tint behind Hero & Fullscreen Player.
- **Player Appearance:** Translucent obsidian floating bar with thin turquoise progress line, crisp cover thumbnail, subtle ambient glow matching current track artwork.
- **Navigation Style:** Minimal 3-item primary nav (**Home / Search / Library**) in a slim obsidian sidebar (desktop) / bottom bar (mobile).
- **Emotional Impression:** Modern, calm, unmistakably Persian without feeling archaic or cliché.
- **Strengths / Weaknesses:** **Lowest implementation cost** (reuses existing obsidian `main.css` architecture; only swaps accent & tightens contrast). Risk: turquoise still sits in the cool teal family if overused — restrained amber + editorial typography keeps it distinct.

### Direction B — **"Editorial Divan" (Warm Paper-Ink & Literary Minimalism)**
- **Philosophy:** Treats music like a modern Persian poetry book (*Divan*) — warm espresso-charcoal dark mode (or optional warm ivory light mode) with expressive editorial typography.
- **Color Direction:** Warm charcoal-espresso canvas (`#110E0C` / `#1A1512`), muted parchment text (`#F5EFE6`), **Terracotta / Pomegranate `#D97757`** accent, warm gold hairline dividers.
- **Typography:** Bold expressive display serif/Persian literary pairing for headings and fullscreen lyrics; crisp sans for dense track lists.
- **Component & Artwork Style:** Larger rectangular/square editorial frames, sharper radii (`6–8px`), magazine-style asymmetric hero and poet/songwriter attribution.
- **Player Appearance:** Minimalist literary bar; fullscreen player feels like reading a vinyl gatefold + poetry page side-by-side.
- **Emotional Impression:** Cultural, soulful, timeless, boutique — zero resemblance to Spotify.
- **Strengths / Weaknesses:** Strongest brand memorability for **S2 (Poetry lovers)**; weaker fit for fast, utilitarian everyday scanning on small Android screens, and higher CSS refactor cost replacing the cool-slate `main.css` palette.

### Direction C — **"Kinetic Pulse" (High-Contrast Monochrome + Dynamic Artwork Color)**
- **Philosophy:** Brutally neutral monochrome UI chrome where **zero fixed brand accent competes with album art** — the app dynamically shifts its hue to match the currently playing track (inspired by Apple Music / Tidal).
- **Color Direction:** Pure deep charcoal/black (`#0A0A0A` / `#141414`), pure white primary buttons, muted neutral grays; accent is 100% dynamic per track cover.
- **Typography:** Ultra-clean geometric sans, bold scale contrast, tight card chrome.
- **Component & Artwork Style:** Borderless artwork-forward tiles, sharp hover elevation, dynamic mesh gradient in Fullscreen Player.
- **Player Appearance:** Edge-to-edge monochrome bar shifting smoothly to track-extracted palette.
- **Emotional Impression:** Sleek, modern, audio-first, ultra-minimal.
- **Strengths / Weaknesses:** Zero Spotify green overlap and works for every genre; risk of **weak standalone brand identity** (unrecognizable without album art) and extra runtime cost/complexity for color extraction across low-end phones.

---

## 4. Competitive Inspiration (Patterns to Learn, Not Copy)

| Platform | Pattern Worth Learning | What NOT to Copy |
|---|---|---|
| **Spotify** | Instant play affordance, clear queue/library ergonomics, rock-solid mini-player hierarchy | Emerald-on-black palette, busy promo carousels & pod/audiobook clutter |
| **Apple Music** | Gorgeous synced lyrics typography, artwork-driven fullscreen immersion, calm editorial spacing | Heavy iOS-only aesthetic & nested navigation |
| **SoundCloud** | Direct creator/track identity, lightweight upload-centric metadata | Visually noisy comment-dense waveforms |
| **YouTube Music** | Seamless search-to-play flow & mood chip filtering | Video-first clutter & cramped thumbnails |

---

## 5. Recommended Direction

**Recommended: Direction A — "Tehran After Dark" (Nocturnal Turquoise & Warm Amber), borrowing Direction C's dynamic artwork tint ONLY inside the Hero & Fullscreen Player and Direction B's poetic typography treatment inside Lyrics.**

**Why:**
1. **Product Strategy Fit:** Matches our Phase 2 positioning (*fast, calm, poetry-forward Persian PWA*) without sacrificing everyday scanning speed for **S1**.
2. **Instant Brand Differentiation:** Replacing Spotify's `#10b981` emerald with **Turquoise (`#2DD4BF`) + Warm Amber (`#F59E0B`)** + Persian lyric editorial moments immediately gives MUSE its own voice.
3. **High Feasibility:** Preserves the already-built obsidian surface hierarchy (`main.css`), minimizing rework so Phase 3 stays focused on P0/P1 delivery.
4. **Resilient on Iranian Networks:** Self-hosting all fonts eliminates Google Fonts latency/blocking risks.

---

## 6. Proposed Token Snapshot *(Pending Approval — Not Implemented)*

| Token Role | Current (`main.css`) | Proposed (Direction A) |
|---|---|---|
| `--surface-0` (Canvas) | `#07080b` | `#07080b` *(keep)* |
| `--surface-1` (Raised) | `#0d0f14` | `#0d0f14` *(keep)* |
| `--accent` (Primary) | `#10b981` *(emerald — Spotify-like)* | `#2DD4BF` *(Firoozeh turquoise)* |
| `--accent-warm` (Editorial / Lyrics) | *(none)* | `#F59E0B` *(warm saffron amber)* |
| `--text-secondary` | `rgba(255,255,255,0.66)` | `rgba(255,255,255,0.72)` *(stronger readability)* |
| `--text-muted` | `rgba(255,255,255,0.32)` | `rgba(255,255,255,0.52)` *(verify AA)* |
| Primary Font | `IRANYekanWeb` local / `Vazirmatn` comment | Single self-hosted Persian font family (confirm `Vazirmatn` vs `IRANYekanWeb`) |

---

## 7. Open Decisions Requiring Approval Before Phase 3.2 (Full Design System)

1. **Approve Visual Direction:** **Direction A ("Tehran After Dark")**, Direction B ("Editorial Divan"), or Direction C ("Kinetic Pulse")?
2. **Canonical Persian Font:** Self-host **`Vazirmatn`** (open-source, variable, great web legibility) or keep bundled **`IRANYekanWeb`** (already in `frontend/src/assets/fonts/`)?
3. **Theme Scope for Closed Beta:** Dark-mode default only for MVP, or ship Light mode simultaneously?

*Please approve one direction (and confirm font + dark-mode scope) before I create the full Design System in Phase 3.2.*
