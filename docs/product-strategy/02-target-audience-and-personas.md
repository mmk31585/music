# MUSE — Phase 2.2: Target Audience & User Personas

> **Date:** 2026-12-25  
> **Grounded In:** `docs/product-strategy/01-product-strategy.md` and Phase 1 audits (`docs/audit/01`–`06`).  
> **Research Honesty Notice:** **No real user interviews, surveys, or analytics cohorts exist yet.** Every segment and persona below is a **behavioral hypothesis** derived from product context and architectural evidence — **NOT** validated research data. Validate during Closed Beta before committing major roadmap bets.

---

## 1. Audience Segmentation (Behavioral)

| Segment | Listening & Discovery Habits | Device / Network Pattern | Playlist & Social Behavior | Fit With Current MUSE |
|---|---|---|---|---|
| **S1. Persian-First Everyday Listeners** *(Primary)* | Daily/near-daily listening during commutes, work, late nights; searches Persian titles/artists/lyrics; switches between classics and newer releases. | Mobile browser / PWA first (mid-range Android, variable bandwidth); occasional desktop at work/home. | Builds personal mood/favorite playlists; shares songs or poetic lines 1-to-1 (Telegram/Instagram). | **Highest** — directly matches RTL-first PWA, Persian search normalization, Phone+OTP, and lyrics focus. |
| **S2. Poetry & Lyrics Enthusiasts** *(Secondary)* | Actively reads lyrics while listening; cares about poets, songwriters, and cultural/seasonal moods; replays meaningful verses. | Mobile-first, fullscreen lyrics view; night-time focused sessions. | High organic sharing of meaningful lines and curated mood playlists. | **High** — leverages existing `lyrics` module + ML Whisper pipeline for a distinct MUSE signature. |
| **S3. Playlist Curators & Taste-Makers** *(Secondary)* | Organizes tracks into themed playlists (road trips, study, nostalgic Persian, etc.); values fast drag/reorder and clean library management. | Desktop + mobile cross-device sync. | Shares playlist links with friends/groups; low interest in complex live rooms initially. | **Medium-High** — matches `playlist` / collaborative playlist foundation once `PageLibrary` & player bugs are fixed. |
| **S4. Independent Uploaders / Closed-Beta Contributors** *(Secondary — Supply Side)* | Uploads personal/owned audio tracks, edits metadata, checks cover art and enrichment results. | Mostly desktop web (upload forms, cover editing). | Wants clean metadata, accurate credits, and simple listener reach. | **Medium (constrained)** — blocked by `MUSE-01` (`upload.CreateDraft` race) and missing artist↔user ownership link (`STATE.md`). |
| **S5. Social Live-Room / Community Seekers** *(Postpone)* | Wants real-time group listening rooms, voice/stage, club discussions, XP/badges. | Mobile + desktop, long synchronous sessions. | High social/gamification expectations. | **Low today** — serverless Vercel degrades WS to 5s polling; defer until core retention is proven. |

---

## 2. Hypothetical User Personas *(All Marked Unvalidated)*

### Persona 1: **Sara — The Commute & Mood Listener** *(HYPOTHESIS — Primary)*
- **Background:** Urban Persian-speaking professional who alternates between phone on the go and laptop during work hours.
- **Listening Habits:** Listens in 20–60 minute bursts (commute, evening wind-down); wants music playing within two taps.
- **Main Goals:** Find a Persian song quickly even with imperfect spelling; replay favorites; keep a simple personal queue without fighting bugs.
- **Frustrations:** Telegram channels dump loose MP3s with no queue/library; global apps feel cluttered, slow to pay for, or awkward in Persian script/RTL.
- **Current Alternatives:** Telegram music channels, local file folders, YouTube/YouTube Music, Spotify (when accessible).
- **Needs & Expected Features:** Fast search (Persian + English), reliable play/pause/previous/next, favorites, simple playlists, fast PWA loading on cellular data.
- **Reasons to Adopt MUSE:** Native Persian search that "just works," clean RTL-first interface, Phone+OTP login with zero password hassle, smooth playback.
- **Reasons to Abandon MUSE:** Slow initial load (`1.7 MB` bundle), playback timeouts (`1500` ms Axios default), surprise logouts on `403`, or broken Previous button at `0:00`.

### Persona 2: **Amir — The Poetry & Night-Time Listener** *(HYPOTHESIS — Secondary)*
- **Background:** Listener who experiences Persian music through **poetry, mood, and emotion** rather than charts alone.
- **Listening Habits:** Focused evening/late-night sessions; often reads lyrics while listening and sends favorite couplets to friends.
- **Main Goals:** Read accurate, readable synced Persian lyrics in fullscreen mode; discover tracks by mood or poetic theme.
- **Frustrations:** Lyrics scattered across spammy web pages; mismatched translations or cramped typography on mobile.
- **Current Alternatives:** Searching lyrics on Google alongside Spotify/YouTube/Telegram audio.
- **Needs & Expected Features:** Crisp Vazirmatn lyrics view, plain/synced toggle, artist/poet credits, one-tap poetic line sharing (future).
- **Reasons to Adopt MUSE:** Lyrics treated as a signature, beautiful Persian-first experience inside the player.
- **Reasons to Abandon MUSE:** Missing/inaccurate lyrics, cluttered player overlays, poor dark-mode contrast.

### Persona 3: **Neda — The Playlist Curator** *(HYPOTHESIS — Secondary)*
- **Background:** Social organizer among friends/family who always builds the playlist for road trips, gatherings, and study sessions.
- **Listening Habits:** Mixes nostalgic Persian classics with fresh tracks; frequently switches between desktop curation and mobile playback.
- **Main Goals:** Create, reorder, rename, and share playlists quickly without friction.
- **Frustrations:** Clunky library pages; losing queue state; broken deep links when sending a playlist to a friend on mobile.
- **Current Alternatives:** Spotify playlists (limited by friend access), YouTube playlists.
- **Needs & Expected Features:** Fast Library tab, reliable drag/reorder, shareable playlist URLs that work cleanly for guests, collaborative playlists (future).
- **Reasons to Adopt MUSE:** Effortless Persian playlist sharing that opens in any mobile browser without requiring an app-store download first.
- **Reasons to Abandon MUSE:** Slow/buggy `PageLibrary`, empty-state dead ends, links requiring login just to preview a playlist.

### Persona 4: **Reza — The Independent Uploader / Contributor** *(HYPOTHESIS — Supply Side)*
- **Background:** Independent musician or curated closed-beta uploader managing owned audio tracks.
- **Listening Habits & Goals:** Upload tracks reliably, attach clean cover art & lyrics, verify metadata, and share playable links with listeners.
- **Frustrations:** Upload errors, missing/broken cover URLs, unintuitive review flows, creator dashboards showing zeros.
- **Current Alternatives:** SoundCloud, personal cloud links, Telegram channels.
- **Reasons to Adopt MUSE:** Clean Persian presentation for their own music and simple invite-gated sharing.
- **Reasons to Abandon MUSE:** Concurrent upload failures (`MUSE-01`), admin/upload timeouts, broken cover resolution.

---

## 3. Jobs To Be Done (JTBD)

| Job | Situation | Motivation | Desired Outcome | Existing Workaround | Opportunity for MUSE |
|---|---|---|---|---|---|
| **Find a specific song** | Hearing a Persian song name or partial lyric | Play it immediately without spelling frustration | Top result matches even with Arabic/Persian letter or ZWNJ differences | Google + Telegram + YouTube | Leverage existing Persian normalization + unified fast search |
| **Discover something for my mood** | Starting a commute, work block, or late-night session | Avoid spending 10 minutes choosing | Press play on a curated/mood pick in <2 taps | Replaying same Telegram folder or YouTube autoplay | Calm Home hero + mood/cultural collections + clear empty states |
| **Connect with the lyrics** | Listening closely to a meaningful Persian song | Understand and savor the words | Crisp, synced, legible Persian lyrics right inside the player | Separate browser tab searching lyrics sites | Unified Lyrics mode + future shareable lyric-card generator |
| **Organize favorites** | Building a personal rotation over weeks | Stop losing good tracks across chats | One clean Library with Liked Tracks & custom playlists | Saved Messages in Telegram | Fast, reliable Library + playlists + guest-to-auth transition |
| **Share a moment with a friend** | A song or line hits emotionally | Express taste or connect with someone | Send a link/card that opens and plays cleanly on mobile | Forwarding an MP3 file or screenshot | Guest-playable deep links + branded Persian lyric share cards |

---

## 4. End-to-End User Journey (Hypothesized + Code-Verified Friction)

```mermaid
flowchart LR
    A["1. Awareness\n(Invite / Shared Link)"] --> B["2. First Visit (/)\nHome & Guest Preview"]
    B --> C["3. Registration\n(/auth Phone + OTP)"]
    C --> D["4. Onboarding\n(Genre Picker)"]
    D --> E["5. First Discovery\n(Home / Search)"]
    E --> F["6. First Playback\n(Audio Stream)"]
    F --> G["7. Repeat & Library\n(Likes / Playlists)"]
    G --> H["8. Sharing\n(Track / Playlist / Lyric)"]
```

| Stage | Key Friction (Verified or Hypothesized) | Opportunity |
|---|---|---|
| **Awareness → First Visit** | Large `1.7 MB` JS bundle hurts first load on mobile networks. | Code-split bundle; keep guest Home fast and immediately playable. |
| **Registration (OTP)** | Tracked `auth-guard` / `403` bugs risk confusing errors; `otpSecondsRemaining` non-reactive. | Smooth Phone→OTP→Username flow with reliable countdown & clear Persian errors. |
| **Onboarding** | `PageGenreOnboarding.vue` (2,139L) unverified live; risk of fatigue before first play. | Make onboarding skippable in 1 tap so users reach music fast. |
| **First Discovery & Playback** | `1500` ms default Axios timeout; `hasPrevious` & `play(src)` bugs. | Raise timeout, fix player controls, guarantee instant feedback on click. |
| **Library & Playlists** | Orphaned pages & heavy `PageLibrary.vue` (2,335L); sparse `EmptyState`s (`17`). | Actionable empty states & fast playlist creation flow. |
| **Sharing & Return** | Guest deep-link preview & lyric sharing not yet signature experiences. | Shareable track/playlist previews + future poetic lyric cards. |

---

## 5. Qualitative Segment Prioritization *(No Invented Scores)*

| Segment | Product Fit | Frequency of Need | Retention Potential | Acquisition Difficulty | Monetization Potential (Long-Term) | Priority |
|---|---|---|---|---|---|---|
| **S1. Persian-First Everyday Listeners** | **High** (core match) | **High** (daily) | **High** (habit-forming) | **Moderate** (invite/word-of-mouth) | **Uncertain** (depends on Iran payment rails & catalog) | **#1 Primary** |
| **S2. Poetry & Lyrics Enthusiasts** | **High** (strong differentiator) | **Moderate–High** | **High** (emotional bond) | **Low–Moderate** (lyric-card sharing) | **Uncertain** | **#2 Secondary** |
| **S3. Playlist Curators** | **Medium–High** | **Moderate** | **High** (switching cost) | **Moderate** | **Moderate** (future pro curation) | **#3 Secondary** |
| **S4. Independent Uploaders** | **Medium** (post-`MUSE-01`) | **Low–Moderate** | **Moderate** | **High** (needs creator value) | **Low near-term** | **#4 Supply (Beta only)** |
| **S5. Social Live-Room Seekers** | **Low today** (polling fallback) | **Low–Moderate** | **Uncertain** | **High** | **Uncertain** | **Defer** |

*Uncertainty note:* Monetization potential for all segments is **explicitly uncertain** until Iranian payment rails, licensing/catalog model, and D30 retention are validated.

---

## 6. Research Assumptions & Validation Questions for Closed Beta

1. **Behavior:** Do beta users actually use MUSE on mobile browser/PWA more than desktop, and on what network speeds?
2. **Auth:** Does Phone+OTP succeed smoothly for first-time Iranian mobile users, or where do they drop off?
3. **Catalog & Search:** What percentage of searches return zero results, and which Persian spelling variants fail?
4. **Lyrics:** How often do listeners open lyrics during playback, and would they share styled lyric cards to Telegram/Instagram?
5. **Library:** Do users prefer liking single tracks or building playlists — and what makes them return on Day 7?
6. **Uploaders:** What friction blocks closed-beta contributors from completing an upload + cover + lyrics flow?

---

## 7. Recommended Primary Target Audience

**Primary Target Audience: S1 — Persian-First Everyday Listeners** *(paired closely with **S2 — Poetry & Lyrics Enthusiasts** as the organic sharing wedge).*

**Why:** Everyday Persian listeners have the **highest frequency of need, strongest match to MUSE's existing strengths** (RTL-first PWA, Persian search normalization, Phone+OTP, Range/redirect streaming), and provide the retention baseline required before expanding into curators, creators, or social live rooms. Focusing on **S1 + S2** keeps the product sharp, small, and shippable without trying to build a feature for every segment.
