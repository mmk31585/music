# Feature & Use-Case Inventory

| Feature Area | Spec File | Coverage Status |
|---|---|---|
| Guest Home landing (no 404 player calls) | `01-onboarding-auth.spec.ts` | Verified (Pass) |
| Auth page & phone input | `01-onboarding-auth.spec.ts` | Verified (Pass) |
| Session persistence on reload | `01-onboarding-auth.spec.ts` | Verified (Pass) |
| Unified Search (`/search`) | `02-discovery-search.spec.ts` | **Failed — no visible input within 15s** |
| Track / Artist / Album entity pages | `02-discovery-search.spec.ts` | Verified (Pass) |
| HTTP `206 Partial Content` Range streaming | `03-player-playback.spec.ts` | Verified (Pass — `bytes 0-1023/48044`) |
| Persistent player across navigation | `03-player-playback.spec.ts` | Verified (Pass, with 5 console errors noted) |
| Library & Playlist detail | `04-library-playlists.spec.ts` | Verified (Pass) |
| Multi-user playlist sharing & `403` ownership | `05-social-listening-party.spec.ts` | Verified (Pass, mocked backend) |
| Listening Party state sync | `05-social-listening-party.spec.ts` | Verified (Pass, mocked backend) |
| 5-viewport horizontal overflow & RTL | `06-visual-a11y-responsive.spec.ts` | Verified (Pass — 0px overflow on all 5) |
| Invalid route 404 handling | `07-adversarial-perf.spec.ts` | Verified (Pass) |
| Non-admin `/admin/users` redirect | `07-adversarial-perf.spec.ts` | Verified (Pass — redirected to `/auth?redirect=/admin/users`) |
