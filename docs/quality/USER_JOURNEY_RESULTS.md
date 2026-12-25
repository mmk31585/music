# User Journey Results

Executed via `cd frontend && npx playwright test tests/e2e/quality/ --reporter=list` (plus retest of updated `02` & `07`).

| Test Case | Result | Measured Output |
|---|---|---|
| Guest landing on Home | Pass | `elapsed=5469ms consoleErrors=0 failedApi=0` |
| Auth page phone input | Pass | `phone input visible, consoleErrors=0` |
| Returning user session persistence | Pass | `session persisted across reload, failedApi=0` |
| Search (Persian, English, mixed, empty) | **Fail** | `input[type="search"], input[type="text"], input:not([type])` not visible after `15000ms` (ARIA tree showed only `Skip to main content` + empty `main`) |
| Entity navigation (`/track`, `/artist`, `/album`) | Pass | `visited /track/track-1, /artist/artist-1, /album/album-1 status=ok` |
| Track stream HTTP `206` Range | Pass | `status=206 contentRange=bytes 0-1023/48044 bytes=1024` |
| Persistent player Track -> Search | Pass | `track->search consoleErrors=5` |
| Library & Playlist detail | Pass | `library & playlist rendered, failedApi=0` |
| Multi-user playlist + `403` + party sync | Pass | `multi-user playlist + 403 ownership + party sync verified` |
| Viewports `360x740`, `390x844`, `768x1024`, `1280x800`, `1440x900` | Pass | Zero horizontal overflow (`scrollW === clientW` on all 5) |
| Invalid route 404 | Pass | `rendered invalid route, consoleErrors=0` |
| Non-admin `/admin/users` | Pass (after assertion fix) | Redirected to `http://localhost:3000/auth?redirect=/admin/users` (`pageErrors=[]`) |
