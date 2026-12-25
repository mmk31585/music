# MUSE — Known Issues (Closed Beta)

| ID | Severity | Issue | Workaround / Plan |
|---|---|---|---|
| **KI-01** | **Critical** | Historical backend `.env` secrets need rotation (`RB-01` / `MUSE-06`) | Human rotates keys before sending beta invites |
| **KI-02** | High | Dual token storage (`localStorage` + non-`HttpOnly` JS cookie) (`MUSE-04`) | Planned P1 before Public Web Launch |
| **KI-03** | Medium | Main JS bundle is `1.2 MB` (`342.92 kB` gzip) | Down from `1.7 MB`; further lazy-loading tracked in `NEXT_REFACTOR_PLAN.md` |
| **KI-04** | Medium | Live Rooms / Stage / Clubs fall back to 5s polling on `*.vercel.app` | Keep out of primary Beta nav |
| **KI-05** | Medium | Remaining `outline-none` / `transition-all` / TS `any` outside core Home/Player | Burn down incrementally in Phase 6/7 |
| **KI-06** | Low | Creator dashboard shows zeros (missing artist↔user ownership link) | Deferred until creator economy phase |
| **KI-07** | Low | Android Capacitor commits (`aeb46ec`, `397751a`) unpushed; `cleartext: true` enabled | Park on branch; harden before APK release |
