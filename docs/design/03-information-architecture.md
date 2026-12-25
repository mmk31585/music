# MUSE — Phase 3.3: Information Architecture & Navigation

> **Date:** 2026-12-25  
> **Grounded In:** `docs/product-strategy/03-product-scope-and-prioritization.md`, `04-muse-mvp-prd.md`, `docs/design/02-design-system.md`, and verified routes in `frontend/src/router/routes/{app,auth}.ts`.  
> **Restriction:** Documentation only — **no application code modified**.

---

## 1. MVP Sitemap (Mermaid)

```mermaid
flowchart TB
    ROOT["MUSE (PWA Shell + Persistent Player)"]

    subgraph PRIMARY["Primary Navigation (3 Items)"]
        HOME["/  Home (app.home)"]
        SEARCH["/search  Search & Explore (search)"]
        LIB["/library  Library (library, auth)"]
    end

    subgraph ENTITY["Entity Detail Routes (Public)"]
        TRACK["/track/:id  Track"]
        ALBUM["/album/:id  Album"]
        ARTIST["/artist/:id  Artist"]
        PL["/playlist/:id  Playlist (public or owned)"]
    end

    subgraph ACCOUNT["Account & Utility (Contextual)"]
        AUTH["/auth  Phone+OTP (guestOnly)"]
        ONB["/onboarding  Genre Picker (skippable)"]
        PROF["/user/:id?  Profile"]
        SET["/settings  Settings (auth)"]
    end

    subgraph OPS["Beta Ops / Admin (Gated)"]
        UP["/upload  Upload Track (perm: upload_track)"]
        ADM["/admin/*  Admin Panel (role: admin)"]
    end

    ROOT --> HOME & SEARCH & LIB
    HOME --> TRACK & ALBUM & ARTIST & PL
    SEARCH --> TRACK & ALBUM & ARTIST & PL
    LIB --> PL & TRACK
    ROOT --> AUTH --> ONB --> HOME
    ROOT --> PROF --> SET
    ROOT --> UP & ADM
```

---

## 2. Route Specification (Preserving Existing `app.ts` / `auth.ts` Routes)

| Route Name | URL Pattern | Access | Status vs. Current Router | Deep-Link / Redirect Behavior |
|---|---|---|---|---|
| `app.home` | `/` | Public | Preserve | Immediate guest discovery; auth adds Personalized section |
| `search` | `/search` | Public | Preserve (`?q=&type=`) | Supports shareable search URLs; `/browse` & `/discover` redirect here |
| `library` | `/library` | Auth | Preserve (`?tab=liked\|playlists\|history`) | `/playlists` & `/recently-played` redirect here (orphan `.vue` files removed later) |
| `playlist.detail` | `/playlist/:id` | Public (if public) / Owner | Preserve | Opens cleanly in mobile browser as guest preview |
| `track.detail` | `/track/:id` | Public | Preserve | Direct play CTA + credits + share |
| `album.detail` | `/album/:id` | Public | Preserve | Tracklist + Play All + artist link |
| `artist.detail` | `/artist/:id` | Public | Preserve | Top tracks + albums + follow |
| `auth` | `/auth` | `guestOnly` | Preserve | `?redirect=` returns user to intended route post-OTP |
| `onboarding` | `/onboarding` | Auth | Keep (1-tap skippable) | Skips cleanly to `/` |
| `user.profile` | `/user/:id?` | Public / Self | Preserve | `/profile` redirects to own profile |
| `settings` | `/settings` | Auth | Preserve | Locale (`fa`/`en`), privacy, sessions, account deletion |
| `app.upload` | `/upload` | Auth + `upload_track` | Preserve (Beta) | Hidden from listeners without permission |
| `admin.*` | `/admin/*` | Auth + `role: admin` | Preserve (Beta) | Separate `LayoutAdmin`; non-admin receives `403` **without** logout |
| `not-found` | `/:pathMatch(.*)*` | Public | Preserve | Branded 404 with link to `/` & `/search` |

**Deferred (Keep Behind Flags / Hide From Primary Nav):** `/social*` (clubs, live rooms, parties), `/gamification`, `/ai/*`, `/videos/*`, `/creator-dashboard`, `/subscription`, `/contributions`.

---

## 3. Navigation Patterns & Responsive Behavior

| Pattern | Desktop (`>= 1024px`) | Tablet (`640–1023px`) | Mobile (`< 640px`) | Why It Exists |
|---|---|---|---|---|
| **Primary Nav** | Fixed `240px` Sidebar (**Home, Search, Library** + Playlist shortcuts) | Compact `72px` rail or top tabs | Fixed **Bottom Nav** (3 items, `safe-area-inset-bottom`) | Keeps core loop 1 tap away everywhere |
| **Header / Topbar** | Back/Forward arrows + compact Search trigger + Profile avatar menu | Same, tighter padding | Brand/Page title + Search icon (optional) + Avatar | Contextual movement & account access |
| **Secondary Nav** | In-page tabs (Library: Liked / Playlists / History; Search: All / Tracks / Artists / Albums) | Horizontal scrollable tabs | Horizontal scrollable pill tabs | Prevents deep route sprawl |
| **Player Navigation** | Bottom `72px` bar; click Lyrics / Queue icons to toggle right panel or Full Player | Floating bottom bar | Docked `56px` Mini Player **above** Bottom Nav; tap opens Full Player sheet | Continuous music without losing page context |
| **Breadcrumbs** | Not used on core listener pages (keeps calm aesthetic); reserved for Admin panel only | Admin only | Back button only | Avoids visual clutter on listener screens |
| **Back Navigation** | Browser + Topbar history arrow | Same | Native-feeling top-start Back arrow on detail pages | Clear hierarchy return |

---

## 4. Navigation States

- **Active Route:** `--accent-subtle` pill + `--accent` (`#2DD4BF`) icon/label + `aria-current="page"`.
- **Hover / Focus:** `--surface-hover` on pointer hover; crisp `--focus-ring` on `:focus-visible`.
- **Collapsed / Expanded Sidebar (Desktop):** Toggle smoothly between `240px` and `72px` (icon-only with tooltips + `aria-label`).
- **Loading:** Top thin progress indicator or geometry-matched page skeleton — **never** blank white screen or unmounting the persistent player.
- **Unauthorized (`401` / `403`):**
  - Unauthenticated on `requiresAuth` route → redirect to `/auth?redirect=<fullPath>`.
  - Authenticated lacking role/permission (`403`) → **stay logged in**, show localized access-denied banner/toast + link to `/`.
  - Transient API error in `auth-guard` → inline Retry UI (never redirect to `/auth`).
- **Not Found (`404`):** Friendly Persian/English empty state with **Go Home** and **Search** CTAs.

---

## 5. Key Navigation Scenarios (Minimum Steps)

1. **Home → Search:** 1 tap on Search nav item (or `/` keyboard shortcut on desktop) → input auto-focused.
2. **Search → Track / Play:** Type query → tap row Play button immediately (0 page leave) **or** tap row title → `/track/:id`.
3. **Artist ↔ Album:** Tap artist name on `/album/:id` → `/artist/:id`; tap album card on `/artist/:id` → `/album/:id`.
4. **Track Playback ↔ Queue:** Tap Queue icon on Mini/Full Player → toggle Queue panel without interrupting audio or leaving current route.
5. **Library ↔ Playlists:** Open Library → tap **Playlists** tab → tap playlist card → `/playlist/:id` (Back returns to exact Library tab).
6. **Profile ↔ Settings:** Tap avatar in Topbar → quick menu (**Profile, Settings, Language, Log out**).

---

## 6. Recommended Final Navigation Structure

- **Primary (Always Visible, 3 Items):** **Home (`/`)** · **Search (`/search`)** · **Library (`/library`)**
- **Persistent Layer:** **Mini Player** (expands to **Full Player** with **Lyrics** & **Queue** tabs)
- **Avatar Menu (Topbar):** **Profile** · **Settings** · *(conditional)* **Upload** / **Admin** · **Log out**
- **Removed From Primary Nav (Deferred / Flagged):** Social Hubs, Live Rooms, Clubs, Gamification, AI pages, Videos, Creator Dashboard, Subscriptions.
