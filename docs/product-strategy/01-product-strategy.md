# MUSE — Phase 2.1: Product Strategy & Positioning

> **Date:** 2026-12-25  
> **Grounded In:** `docs/audit/01-project-discovery.md`, `docs/audit/04-ux-product-audit.md`, `docs/audit/06-final-audit-and-roadmap.md`, and `AGENTS.md`.  
> **Honesty Note:** Market comparisons below reflect **widely established structural traits** of major platforms — no market-share numbers, revenue figures, or fabricated user-research statistics are invented. Product assumptions requiring real cohort validation are explicitly flagged in Section 9.

---

## 1. Product Vision & Mission

- **Vision:** Become the most thoughtful, culturally native home for Persian music — where discovering a song, reading its poetry, and building a personal listening library feels effortless, fast, and distinctly Iranian.
- **Mission:** Give Persian-speaking listeners and independent uploaders a reliable, RTL-first, low-bandwidth-friendly music platform designed around **Persian language, mood, poetry, and community taste** — without forcing them through cluttered, Western-centric apps.

---

## 2. Product Identity

- **What MUSE is today (verified fact):** A closed-beta, invite-gated, Persian-first/RTL-first web & PWA music streaming platform (Go/Gin backend + Vue 3 SPA + Capacitor Android experiment) where playback is powered by user-owned/uploaded audio — **not** a globally licensed major-label catalog.
- **Category:** Culturally specialized **music streaming, personal library & poetry-forward discovery platform** for the Persian-speaking market.
- **Problem it solves (hypothesis grounded in context):**
  - Global platforms treat Persian music as a secondary locale (weak Persian script normalization/search, awkward LTR-first layouts, limited cultural curation, frequent payment/access friction for Iranian users).
  - Fragmented local/Telegram/website music sharing gives listeners files to download, **not** a unified, persistent listening experience with synced lyrics, queues, playlists, and cross-device libraries.
- **What users should associate with MUSE:**
  1. **Effortless Persian discovery** — searches that understand Arabic/Persian letters, ZWNJ, and diacritics natively.
  2. **Poetry-forward listening** — lyrics treated as a first-class editorial artifact, not a hidden drawer.
  3. **Fast, calm, reliable playback** — works gracefully on slower mobile networks and PWA installs.
  4. **Cultural warmth** — distinct from generic emerald-on-black global templates.
- **What MUSE must deliberately NOT become:**
  - Not a bloated super-app trying to ship live audio rooms, club forums, video networks, XP games, and AI chatbots before core playback is rock-solid.
  - Not a major-label-dependent Spotify clone competing on 100M+ licensed catalog breadth.
  - Not a torrent/scraping aggregator.

---

## 3. Positioning Statement

> **For** Persian-speaking music listeners (and closed-beta independent contributors) **who** want a coherent, reliable, Persian-native alternative to fragmented downloads and poorly localized global apps, **MUSE** is a **Persian-first music streaming & discovery platform** that combines **native Persian search, fast playback, and poetry/lyrics-forward listening** in a calm RTL-first web/PWA experience — **unlike** global platforms built around Western catalogs and layouts, or Telegram channels that lack true library, queue, and playlist workflows.

---

## 4. Value Proposition

- **Primary Value Proposition:** *Your Persian music library, search, and synced poetry — finally in one fast, RTL-first player built for how Persian listeners actually discover and share music.*
- **Supporting Value Propositions:**
  1. **Search that actually understands Persian:** Backend normalization (`NFKC`, Arabic→Persian mapping, ZWNJ/tatweel/diacritics stripping, digit normalization) reduces missed queries compared to naive substring matching.
  2. **Works on real-world Iranian networks:** PWA runtime caching, lightweight redirect-based streaming (`STREAM_MODE=redirect`), and a clear target to cut the `1.7 MB` bundle down make MUSE usable on mid-range phones and variable bandwidth.
  3. **Poetry & lyrics as a shareable moment:** Synced/karaoke lyrics infrastructure already exists (`lyrics` module + ML Whisper pipeline), creating a natural path to high-affinity Persian lyric-card sharing.
  4. **Personal & transparent curation:** Home combines Featured, New Releases, Personalized, Recently Played, and Popular without overwhelming algorithmic dark patterns.
- **Functional Benefits:** Zero-friction search across Persian/English titles, reliable queue & playlist management, Phone+OTP onboarding with Iranian mobile validation (`internal/common/phone`), PWA installability.
- **Emotional Benefits:** Feeling *seen* in one's own language and culture; calm immersion in music and poetry without visual clutter.

---

## 5. Competitive Positioning

| Dimension | Spotify | SoundCloud | YouTube Music | Apple Music | **MUSE (Strategic Target)** |
|---|---|---|---|---|---|
| **Discovery** | Algorithmic leader (global) | Indie/community reposts | Video + autoplay graph | Editorial + mood | **Persian mood, poetry, era & cultural-moment curation** |
| **Persian Search** | Good, not Persian-tuned | Weak / inconsistent tags | Strong via Google index | Moderate | **Native Persian normalization (verified in backend)** |
| **Playback & Speed** | Polished, heavy native apps | Reliable, ad-heavy free | Good, video overhead | Polished, ecosystem-locked | **Lean RTL-first PWA, low-bandwidth friendly** |
| **Lyrics / Poetry** | Musixmatch synced lines | Minimal | Basic | Best-in-class synced | **Signature poetry-forward & shareable Persian lyric cards** |
| **Artist / Uploader** | Label-distributor gated | Open creator uploads | Video upload ecosystem | Label-gated | **Closed-beta invite-gated uploads (owned content)** |
| **Social** | Blend, collaborative playlists | Comments on waveform | Minimal | SharePlay | **Lightweight shareable playlists & lyric cards (defer rooms)** |
| **Catalog Reality** | Massive licensed | Massive UGC | Massive UGC + official | Massive licensed | **Small, focused, user-owned/curated (NOT competing on breadth)** |
| **Monetization** | Subs + Ads | Creator + Subs | Subs + Ads | Subs | **Deferred in core phase; prove retention first** |

**Key Differentiation Gap:** None of the global leaders combine **Iranian mobile-native access (Phone+OTP/PWA), deep Persian script search, calm RTL-first design, and poetry/lyrics-centric sharing** into one focused experience. Trying to out-Spotify Spotify on catalog breadth or live-room complexity is unwinnable; owning the *Persian listening & poetry experience* is defensible.

---

## 6. Product Principles (6 Guiding Principles)

1. **Core Playback Is Sacred:** No feature ships or stays prominently exposed if it compromises search speed, audio start time, pause/resume accuracy, or session stability.
2. **Persian-Native, Not Translated:** Search, sorting, typography (Vazirmatn + optional editorial serif/Nastaliq moments), digits, OTP validation, and cultural moments are designed *in* Persian first — English is supported cleanly without hardcoding `dir="rtl"`.
3. **Calm Over Cluttered:** Primary navigation centers on **Home, Search, Library**. Secondary experiments stay behind flags or nested menus until earned by usage.
4. **Poetry Is a First-Class Object:** Lyrics, songwriter/poet credits, and shareable lines are core to how Persian listeners bond with songs.
5. **Fast on Imperfect Networks:** Every frontend bundle increase, API timeout, and audio request is judged against mid-range mobile devices and constrained bandwidth.
6. **Honest Scope & Earned Complexity:** We validate retention with an invite-only core cohort before investing in live rooms, monetization, creator payouts, or native app-store launches.

---

## 7. Strategic Choices & Trade-offs

| Decision | Choice | Trade-off |
|---|---|---|
| **Primary Product Direction** | **Focused Persian-First Streaming & Poetry Discovery PWA** | Delays flashy social/AI features in exchange for rock-solid core listening & higher retention. |
| **Secondary Opportunities** | Collaborative playlists, clean shareable lyric cards, simple "why recommended" hints | High word-of-mouth potential at low engineering cost vs. complex real-time systems. |
| **Features to Postpone** | Live Rooms, Listening Parties, Music Clubs, expanded Gamification (XP/badges), AI Mood/Playlist generators, Creator revenue dashboards, native Play Store/App Store launches | Leaves existing prototypes dormant behind flags, but eliminates maintenance drag and serverless WS polling pain. |
| **Features to Reconsider / Remove** | Dead duplicate pages (`PagePlaylists`, `PageRecentlyPlayed`, `PageBrowse`), parallel unused `pages/app/home/`, legacy unmounted passwordless auth, duplicate follow/play-history tables | Short-term cleanup effort yields major clarity and lower bug rate. |
| **Visual Differentiation** | Move gradually from Spotify-like `#10b981` emerald-on-black toward a distinctive Persian palette (e.g., turquoise/lapis/warm amber) during Phase 2+ design pass | Small design-token refresh cost for strong brand memorability. |

---

## 8. Explicit Non-Goals (Next 6 Months)

- Competing with Spotify/YouTube Music on global licensed catalog size.
- Launching paid subscriptions/payment gateway integrations before Closed Beta retention is proven.
- Operating persistent WebSocket live-audio/stage rooms on serverless Vercel hosting.
- Scraping third-party catalogs or shipping copyrighted content without ownership rights.
- Publishing native iOS/Android store releases before the Web/PWA core passes P0/P1 quality gates.

---

## 9. Key Assumptions Requiring Validation

| # | Assumption (Hypothesis) | Validation Method |
|---|---|---|
| A1 | Persian listeners actively prefer a dedicated RTL web/PWA library over Telegram channels / global apps. | Closed Beta cohort retention (D7/D30 return rate) + qualitative exit/feedback survey. |
| A2 | Phone+OTP via Iranian mobile numbers converts better than email/password for the target audience. | Track OTP request → verify → first-play funnel completion rate. |
| A3 | Synced Persian lyrics & shareable lyric cards drive organic sharing more than playlists alone. | Measure share-button clicks per 100 plays when shipped. |
| A4 | Invite-gated curated uploads provide enough catalog depth to sustain repeat listening for beta testers. | Track unique tracks played/user/week and "zero-result" search rate. |
| A5 | A smaller nav (Home, Search, Library) improves engagement vs. exposing 10+ beta tabs. | Compare task completion & session depth after nav simplification. |

---

## 10. Recommended Product Direction (Final Recommendation)

**Recommended Direction: Build a focused, fast, poetry-forward Persian Music Streaming PWA (Core First, Social Later).**

**Why:** MUSE already has the hardest foundational ingredients working — a hardened Go API, native Persian search normalization, Phone+OTP Iranian auth, Range/redirect streaming, ML Whisper lyrics infrastructure, and a calm Home/Design-System base. What threatens it right now is **fragmentation and sprawl**, not missing features. Focusing ruthlessly on **playback reliability + Persian search + playlists/library + signature lyrics/poetry experience** lets MUSE ship a genuinely memorable Closed Beta in weeks rather than chasing an unsustainable Spotify feature-parity race.
