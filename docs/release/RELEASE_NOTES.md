# MUSE — Release Notes (`v0.1.0-beta.1` Candidate)

## Highlights
- **New Visual Identity ("Tehran After Dark"):** Nocturnal obsidian surfaces paired with Firoozeh turquoise (`#2DD4BF`) and warm saffron amber (`#F59E0B`) accents, accessible focus rings, and improved dark-mode text contrast.
- **Reliability & Playback Fixes:**
  - Raised default API timeout (`1500ms` → `30000ms`) for reliable cold-start & mobile playback.
  - Fixed Previous button at `0:00` when a previous track exists in the queue.
  - Fixed pause/resume accidentally restarting the current track from `0:00`.
  - Fixed audio fade timer cleanup on track switches/disposal.
- **Auth & Security Hardening:**
  - Standard HTTP `403` permission errors no longer log you out or wipe your session.
  - Transient permission-check errors no longer bounce you to the login screen.
  - Atomic Redis Lua rate limiting, collision-free atomic upload slots, restricted `?token=` streaming auth, and SSRF guard on URL imports.
- **Performance & Quality:**
  - Main frontend JS bundle reduced by **~29%** (`1.7 MB` → `1.2 MB` / `342.92 kB` gzip).
  - Removed 15 dead/duplicated frontend files and dead backend player code.
  - Full backend `-race` suite passes offline with `miniredis` + 9 newly tested modules.
