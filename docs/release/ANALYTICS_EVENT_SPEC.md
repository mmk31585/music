# MUSE — Privacy-Safe Analytics Event Specification

> Reuse existing backend `POST /api/v1/analytics/events` (no duplicate analytics pipeline). Never attach raw phone numbers, tokens, emails, or PII.

| Event Name | Trigger | Required Properties | KPI / Purpose |
|---|---|---|---|
| `signup_started` | User submits phone on `/auth` | `client_type` (`web`/`pwa`) | Auth funnel top |
| `otp_verified` | OTP accepted | `is_new_user`, `duration_ms` | Signup/login conversion |
| `onboarding_completed` | Genre picker finished or skipped | `genre_count`, `skipped` | Onboarding friction |
| `page_viewed` | Route transition complete | `route_name`, `locale` | Navigation usage |
| `search_submitted` | Search query executed | `query_length`, `result_count`, `has_persian` | Zero-result % |
| `search_result_selected` | User clicks/plays a result | `entity_type`, `position` | Search relevance |
| `track_play_started` | Audio begins playing | `track_id`, `source`, `stream_mode` | First-play conversion |
| `track_play_completed` | Track completed or qualified (`>=30s`/`50%`) | `track_id`, `listened_ms` | Engagement & retention |
| `track_play_failed` | Audio error / timeout | `error_code`, `stream_mode` | Playback reliability |
| `playlist_created` | New playlist saved | `is_public` | Playlist adoption |
| `track_liked` | Track liked | `track_id` | Library adoption |
| `pwa_install_prompt_shown` | Browser install prompt displayed | `platform` | PWA reach |
| `pwa_installed` | User completes PWA install | `platform` | PWA adoption |
