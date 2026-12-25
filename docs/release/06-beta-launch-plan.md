# MUSE — Phase 5.6: Beta Launch & Release Operations Plan

> **Safety Note:** No public deploy, DNS change, or user invitation has been triggered.

## 1. Controlled Invite-Only Rollout
- **Cohort 1 (Days 1–3):** Internal team + 3–5 trusted listeners. Validate OTP, playback, search, playlists, and Sentry error volume.
- **Cohort 2 (Days 4–10):** 15–30 invited Persian music listeners (`INVITE_CODE`-gated). Collect qualitative feedback and monitor `analytics` funnel.
- **Cohort 3 (Days 11–21):** Expand gradually to 50–100 beta testers only if Cohort 2 shows stable playback, zero SEV-1 incidents, and healthy D7 return signals.

## 2. Versioning & Build Identification
- Use Semantic Versioning tags (`v0.1.0-beta.1`, `v0.1.0-beta.2`, ...) in both `music-backend` and `music-frontend`.
- Record exact commit SHAs for both submodules + parent `music` pointer in every release note.

## 3. Lightweight Feedback Loop (No Heavy New Tools)
- Pin one direct feedback channel (e.g., Telegram beta group or GitHub Issues template) with a simple 3-field report: *What happened / Device & Browser / Screenshot (no tokens/passwords)*.
- Triage daily: **SEV-1** (auth/playback outage) → immediate hotfix/rollback; **UX friction** → batch into weekly Phase 6 polish PRs.
