# MUSE Persian Positioning & Differentiation

## Core Strategic Thesis
MUSE should **not** compete with ad-heavy MP3 download sites on `دانلود آهنگ جدید`.
Instead, MUSE owns the high-retention **Persian Music Discovery & Mood Experience** space:

1. **Context-Aware AI Mood Discovery** (`/ai/mood-explorer`) — users describe what they need right now (`آرام بدون غم`, `رانندگی شبانه اتمسفریک`, `تمرکز و مطالعه`) and immediately listen.
2. **Real-Time Multi-Device & Synced Listening** — cross-device playback control (Web, Desktop Tauri 2, Native Android) + synced LRC lyrics.
3. **Personalized Gamified Listening** — daily/weekly Persian missions, streak check-ins, badges, and leaderboards.
4. **Curated Persian & International Discovery** (`/explore`, `/recommendations/popular`, `/recommendations/recent`).

## Content & Compliance Guardrails
- Target streaming/discovery/mood/playlist/artist queries only — never promise downloads where unsupported.
- Never index unauthorized full copyrighted lyrics.
- Keep staging/preview deployments excluded from search (`noindex`).
