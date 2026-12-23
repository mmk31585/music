# MUSE Search & Music Discovery Hub Specification

> Canonical product, UX, backend, ranking, and analytics specification for MUSE's unified search experience.

## 1. Core Principles

1. **Unified:** One search box, one query, grouped results across Tracks, Artists, Albums, Playlists, and Genres — never force users to choose entity type before typing.
2. **Fast:** Debounced autocomplete (200–300ms, cancel stale requests) after 2+ characters with grouped suggestions (5–8 items).
3. **Relevant:** Exact and prefix matches always outrank raw popularity; personalization stays subtle so users can discover music outside their usual taste.
4. **Bilingual-First:** Full Persian + English + mixed-script normalization (`ي→ی`, `ك→ک`, ZWNJ handling, whitespace collapse, case folding) without mutating display titles or URLs.

## 2. Four Search States (UX Flow)

| State | Behavior |
|---|---|
| **Initial (empty query)** | Recent searches (removable individually or clear all), genres, moods, explore shelves, and optional personalized picks. |
| **Typing (Autocomplete)** | Debounced 200–300ms after ≥2 chars; abort previous in-flight request; grouped suggestions (Artist / Track / Album); `Enter` or "Show all results" opens full results. |
| **Unified Results (`type=all`)** | Grouped sections: Top Result → Tracks → Artists → Albums → Playlists, each with "See all" to switch tabs. |
| **Filtered Tab (`track\|artist\|album\|playlist\|genre`)** | Preserves query, per-type pagination/load more, reuses cached results when switching tabs. |

## 3. Card & Interaction Parity with Home

- All track cards on Search reuse **`HomeTrackCard`** (`src/components/music/home/TrackCard.vue`) with `:is-playing` and `:is-audio-playing` bound so active tracks show the accent tint, equalizer bars, and Pause state consistently with Home.
- Search grid cards (albums, artists, moods) use Home's borderless resting surface with smooth hover lift (`box-shadow: 0 10px 28px rgba(0, 0, 0, 0.24)`, `translateY(-2px)`).
- Every track supports Play, Add to Queue, Add to Playlist, Like/Save, Go to Album/Artist, and Share via the shared `ContextMenu`.
- Keyboard UX: `/` focuses search (when not typing in an input/textarea), `Esc` dismisses suggestions, `ArrowUp`/`ArrowDown` navigate suggestions, `Enter` selects.

## 4. Backend Architecture (Go + PostgreSQL First)

Start with PostgreSQL (Full-Text Search + `pg_trgm` fuzzy matching + custom Go ranking) before introducing dedicated search infrastructure.

### Proposed Endpoints

- `GET /api/v1/search?q=<query>&type=all|track|artist|album|playlist|genre&page=1&limit=20`
- `GET /api/v1/search/suggestions?q=<prefix>`
- `GET /api/v1/me/search-history`
- `DELETE /api/v1/me/search-history/:id`
- `DELETE /api/v1/me/search-history`

### Unified Response Contract

```json
{
  "query": "malibu",
  "normalized_query": "malibu",
  "total": 12,
  "groups": {
    "top_result": { "type": "track", "id": "track_123", "title": "Malibu", "subtitle": "Isam", "image_url": "..." },
    "tracks": { "items": [], "total": 3, "has_more": false },
    "artists": { "items": [], "total": 1, "has_more": false },
    "albums": { "items": [], "total": 2, "has_more": false },
    "playlists": { "items": [], "total": 6, "has_more": true }
  }
}
```

## 5. Ranking Priority

1. Exact title match
2. Exact artist name match
3. Combined title + artist token match
4. Prefix / partial title match
5. Album / playlist match
6. Fuzzy match (`pg_trgm` threshold; label weak matches clearly)
7. Popularity & subtle personal relevance as tie-breakers

## 6. Search Analytics Events & KPIs

Events: `search_opened`, `search_submitted`, `search_suggestions_viewed`, `search_suggestion_selected`, `search_results_viewed`, `search_filter_applied`, `search_result_clicked`, `search_result_played`, `search_no_results`, `search_result_abandoned`, `search_history_cleared`.

**Privacy rule:** Do not log raw search strings by default; store anonymized/normalized metadata (`query_id`, `query_length`, `result_count`, `active_filter`, `result_position`, `search_latency_ms`, `has_exact_match`).

KPIs: **Search Success Rate**, **Search-to-Play Conversion**, **Zero Results Rate**, **Time to First Useful Result**, **Search Abandonment Rate**, **Autocomplete Selection Rate**.

## 7. Phased Roadmap

- **P0:** Unified Search (`all` + type tabs), Autocomplete, Recent Searches, Exact/Prefix/Partial match, Persian+English normalization, `HomeTrackCard` parity & actions, Loading/Empty/Error states, basic analytics.
- **P1:** Typo tolerance (`pg_trgm`), Lyrics search (licensed/owned lyrics only, labeled `Lyrics match`), Year/Genre filters, persistent server-side search history.
- **P2/P3:** Semantic/natural language mood search, voice search.
