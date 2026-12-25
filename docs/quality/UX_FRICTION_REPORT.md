# UX Friction Report

| Screen / Flow | Observation | Impact | Recommendation |
|---|---|---|---|
| `/search` cold navigation | Page rendered empty `<main>` with no visible input after `15000ms` | Users landing directly on `/search` cannot type a query | Ensure `PageSearch.vue` renders its search input immediately without blocking on optional API calls |
| Guest Home first load | First load elapsed `5469ms` in Vite dev mode (`0` console errors, `0` failed API calls) | Slow perceived startup in unbundled dev; measure against production preview (`vite preview`) | Verify LCP against built `dist/` bundle |
| `/admin/users` unauthorized redirect | Properly redirects to `/auth?redirect=/admin/users` | Good UX for returning to intended route after login; admins/non-admins are safely blocked | Consider showing a brief toast explaining why access was redirected |
| `track -> search` transition | 5 console errors emitted while switching routes | May indicate unhandled rejected requests or missing guards on unmounted/mocked resources | Capture and assert exact console error texts in CI |
