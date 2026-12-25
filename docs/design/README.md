# MUSE — Phase 3 Design Direction, Design System & Handoff

This directory contains the complete, implementation-ready **textual design & UX specifications** for MUSE's **Closed Beta MVP**. No application source code was modified, and no Figma mockups are claimed.

## Document Index

| File | Phase | Focus |
|---|---|---|
| [01-design-direction.md](./01-design-direction.md) | 3.1 | Current visual audit (`main.css` / `fonts.css`), 6 design principles, 3 distinct directions, competitive inspiration, and recommended **Direction A ("Tehran After Dark")** |
| [02-design-system.md](./02-design-system.md) | 3.2 | Master design-system spec mapping cleanly to Tailwind v4 tokens, typography/RTL, interaction/motion, responsive tiers, and WCAG AA accessibility |
| [tokens.md](./tokens.md) | 3.2 | Full design-token naming convention and 1:1 migration map from `#10b981` emerald to `#2DD4BF` turquoise + `#F59E0B` warm amber |
| [components.md](./components.md) | 3.2 | Purpose, anatomy, variants, states, responsive behavior, and a11y specs for Navigation, Music, and Interface components |
| [03-information-architecture.md](./03-information-architecture.md) | 3.3 | MVP sitemap (Mermaid), route preservation table, 3-item primary nav (`Home / Search / Library`), responsive nav, and states |
| [04-core-user-flows.md](./04-core-user-flows.md) | 3.4 | All 15 approved MVP user flows with Mermaid flowcharts, playback state machine, error/empty/loading states, and 12 critical interactions |
| [05-screen-specifications.md](./05-screen-specifications.md) | 3.5 | Screen inventory, component mapping, responsive & UI state matrices, verified API requirements, and specs for all 16 MVP screens |
| [06-design-review-and-handoff.md](./06-design-review-and-handoff.md) | 3.6 | **Start here for Phase 4:** Consistency review, P0 coverage check, technical feasibility, design debt, `DES-01`–`DES-12` handoff table, and **Conditional GO** recommendation |

## Visual Baseline (Pending Final Confirmation)
- **Direction A — "Tehran After Dark":** Existing obsidian surfaces (`#07080b`–`#202430`) + **Firoozeh Turquoise (`#2DD4BF`)** + **Warm Saffron Amber (`#F59E0B`)** + single self-hosted Persian font (`Vazirmatn` or `IRANYekanWeb`, awaiting human choice).

## Engineering Handoff Quick Start
1. Start behavioral fixes immediately (`DES-02`, `DES-03`, `DES-04`, `DES-05`, `DES-07`, `DES-12`) — zero visual approval dependency.
2. Confirm Direction A + font choice before running `DES-01` (`main.css` / `fonts.css`).
3. Reuse existing components in `frontend/src/components/`; never introduce a duplicate CSS framework or parallel token layer.
