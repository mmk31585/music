# MUSE Product Intelligence — Analytics Specification

> Living specification for Product Analytics, Event Taxonomy, Admin Dashboard, Privacy Policy, and AI Analyst workflows.

## 1. Core Principles

1. **Distinguish intent from outcome:** Never equate `playback_requested` with `playback_started` or `qualified_listen`.
2. **Privacy by default:** Never log passwords, OTPs, full Party chat messages, raw form inputs, or precise location/IP as general analytics properties.
3. **Non-blocking collection:** Analytics failures must never interrupt playback, search, or playlist actions.
4. **First-party contract:** Keep MUSE's event taxonomy independent of any external provider (e.g., PostHog).
5. **Deduplication:** Every event carries a unique `event_id` (UUID); retries must not double-count.

## 2. Canonical Event Schema

```json
{
  "event_id": "uuid",
  "event_name": "snake_case_action",
  "event_version": 1,
  "occurred_at": "ISO-8601 UTC",
  "received_at": "ISO-8601 UTC",
  "user_id": "pseudonymous-uuid | null",
  "anonymous_id": "device-uuid",
  "session_id": "analytics-session-uuid",
  "platform": "web | mobile",
  "device_type": "desktop | mobile | tablet",
  "locale": "fa-IR | en",
  "context": { "page": "album", "source": "album_tracklist" },
  "properties": {}
}
```

## 3. Event Domains (12)

| # | Domain | Key Events |
|---|---|---|
| 01 | Auth & Onboarding | `signup_started`, `otp_requested`, `otp_verified`, `login_completed`, `onboarding_completed`, `onboarding_abandoned` |
| 02 | Navigation & UX | `page_viewed`, `navigation_item_clicked`, `modal_opened`, `tab_changed`, `ui_error_shown` |
| 03 | Music Playback | `playback_requested`, `playback_started`, `playback_paused`, `playback_seeked`, `playback_skipped`, `playback_completed`, `playback_failed` |
| 04 | Search & Discovery | `search_opened`, `search_submitted`, `search_result_clicked`, `search_no_results`, `discovery_item_impressed`, `discovery_item_clicked` |
| 05 | Library & Favorites | `library_opened`, `track_liked`, `track_unliked`, `artist_followed`, `artist_unfollowed` |
| 06 | Playlist | `playlist_created`, `playlist_opened`, `playlist_track_added`, `playlist_track_removed`, `playlist_reordered`, `playlist_shared` |
| 07 | Lyrics | `lyrics_opened`, `lyrics_mode_changed`, `lyrics_line_seeked`, `lyrics_unavailable_shown` |
| 08 | Artist & Album | `artist_page_viewed`, `album_page_viewed`, `album_play_started`, `album_completed` |
| 09 | Recommendations | `recommendation_impressed`, `recommendation_clicked`, `recommendation_play_started`, `recommendation_saved`, `recommendation_dismissed` |
| 10 | Social & Party | `party_created`, `party_invitation_sent`, `party_joined`, `party_queue_item_added`, `party_queue_item_voted`, `party_message_sent` |
| 11 | Multi-Device | `device_registered`, `device_connected`, `playback_transfer_requested`, `playback_transfer_succeeded`, `playback_transfer_failed`, `remote_playback_command_sent` |
| 12 | Reliability & Keyboard | `shortcut_executed`, `shortcut_help_opened`, `shortcut_tour_completed`, `api_request_failed`, `audio_load_failed`, `websocket_disconnected` |

## 4. Core KPI Definitions

- **DAU / WAU / MAU:** Unique active users with at least one meaningful event in the window.
- **Activation (P0):** New user completes first successful `playback_started`.
- **Qualified Listen:** Playback reaching minimum duration/percentage threshold (distinct from accidental clicks).
- **Early Skip Rate:** Skips before threshold divided by eligible playback starts.
- **Search-to-Play Conversion:** Searches leading to `playback_started` divided by eligible searches.
- **Playback Success Rate:** `playback_started` divided by `playback_requested`.

## 5. Key Funnels

- **Signup:** `signup_started` → `otp_requested` → `otp_verified` → `onboarding_completed` → `playback_started`
- **Discovery:** `home_viewed` → `recommendation_impressed` → `recommendation_clicked` → `playback_started` → `track_liked`
- **Playlist:** `library_opened` → `playlist_created` → `playlist_track_added` → `playlist_play_started`
- **Party:** `party_created` → `party_invitation_sent` → `party_joined` → `party_queue_item_added`

## 6. AI Analyst Tool Contracts (Read-Only)

- `get_product_overview()`
- `get_metric(metric_id, date_range)`
- `get_funnel(funnel_id, date_range)`
- `get_retention(cohort_definition, date_range)`
- `compare_cohorts(cohort_a, cohort_b)`
- `get_feature_adoption(feature_id)`
- `get_event_breakdown(event_name, filters)`
- `get_error_summary(date_range)`

Every AI finding must separate **observation**, **evidence**, **hypothesis**, **uncertainty**, and **proposed experiment** — correlation is never treated as causation.

## 7. Current Implementation Map

- Backend ingestion: `POST /api/v1/analytics/events` (`backend/internal/modules/analytics/`)
- Backend admin overview: `GET /api/v1/admin/analytics/overview`
- Frontend playback reporting: `frontend/src/stores/player.ts` (`emitHomePlaybackEvent` → `/analytics/events`)
- Admin dashboard: `frontend/src/pages/admin/PageAdminAnalytics.vue` (with JSON/Markdown export bundle for AI analysis)
