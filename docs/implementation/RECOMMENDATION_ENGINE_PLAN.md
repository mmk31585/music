# MUSE — Music Classification, Taste Profiling & Recommendation Engine Plan

## 1. Live Catalog & Telemetry Snapshot (Read-Only Analysis)
- **Catalog size:** 51 tracks, 60 artists, 96 `track_artists` rows (heavy `feat.` collaboration graph), 36 genres, 67 `track_genres` links.
- **Observed user signals:** 189 `listening_history` plays, explicit `liked_tracks`, `user_genres` onboarding selections, `taste_profiles`, and `user_affinities`.
- **Key data findings in the 51-track catalog:**
  1. **Genre fragmentation:** Tracks use overlapping labels (`"Hip Hop"`, `"Hip-Hop"`, `"Rap"`, `"pop rap"`, `"Hip Hop & Pop"`, `"Alternative"`, `"Alternative & Pop"`, `"Pop"`, `"synth-pop"`, `"R&B"`). Exact SQL `g.name = $1` misses cross-label similarity.
  2. **Unclassified (`no genre`) tracks:** Several tracks (e.g. by `Isam`, `TM Bax`, `Hoomaan`, `Youngferi`) have no direct `track_genres` row even though their primary/featured artists have sibling tracks with clear genres (`Isam → Hip-Hop/Rap`, `TM Bax → R&B`).
  3. **Multi-artist collaborations ignored:** `recommendation/repository.go` only inspects `tracks.artist_id`, ignoring the 96 `track_artists` primary + featured rows.
  4. **Stale taste profiles:** `HomeFeedService.BuildFeed` never triggers `RecomputeProfile`, and `debounceDuration = 1h` / `debounceBatchSize = 10` is too slow for a 51-track beta where every 1–2 likes or plays should immediately adapt recommendations.
  5. **Missing cover fallback & artist clustering:** `GetBestTracks`, `GetRecentTracks`, and `GetSimilarTracksByMeta` omit `LEFT JOIN media_assets m_cover`, and shelves lack per-artist diversity caps (allowing 1 artist to fill 5+ slots in a 10-track shelf).
  6. **Frontend shelf queue drop & guest cold-start:** `playHomeTrack` in `useHome.ts` drops the rest of the recommended shelf queue when `audio_url` is not pre-signed with `/stream`, and guests see zero `"Because you listened to…"` shelves even when they have local play history.

---

## 2. Architecture & Scoring Upgrades

### A. Canonical Genre Family Classification (`backend/internal/modules/recommendation/classifier.go`)
Map raw Persian & English genre strings into canonical multi-family clusters:
- `hip_hop_rap`: `hip hop`, `hip-hop`, `hiphop`, `rap`, `pop rap`, `trap`, `drill`, `هیپ هاپ`, `هیپ‌هاپ`, `رپ`
- `rnb_soul`: `r&b`, `rnb`, `r & b`, `soul`, `neo-soul`, `rhythm and blues`, `آر اند بی`
- `pop`: `pop`, `synth-pop`, `dance pop`, `indie pop`, `persian pop`, `پاپ`
- `alternative_indie`: `alternative`, `indie`, `alt-pop`, `alternative & pop`, `آلترناتیو`
- `electronic`: `electronic`, `edm`, `house`, `techno`, `synthwave`, `ambient`, `lo-fi`, `الکترونیک`
- `rock`: `rock`, `alt-rock`, `post-rock`, `metal`, `راک`
- `traditional_persian`: `traditional`, `persian classical`, `folk`, `سنتی`, `تلفیقی`, `فولک`

Compound tags like `"Hip Hop & Pop"` or `"Alternative & Pop"` map to **both** families so cross-genre bridges work naturally.

### B. Multi-Signal Track Similarity (`SimilarTracks` & `GetSimilarTracksByMeta`)
Score candidate tracks `t != seed` using weighted signals:
1. **Shared artist (primary OR featured via `track_artists`):** `+5.0`
2. **Same album (`album_id`):** `+2.5`
3. **Exact genre overlap (`track_genres`):** `+4.0`
4. **Canonical genre-family overlap** (including **artist-inferred genres** when a track has no direct genre tags!): `+2.5`
5. **Co-occurrence / collaborative listening boost** (`listening_history`: users who played/liked `seed` also played/liked `t`): `+3.0`
6. **Popularity / like quality tie-breaker:** `+0.5 * log1p(likes*3 + plays)`
7. **Diversity rerank:** Cap max **2 tracks per artist** on discovery shelves (`ForYou`, `Similar`, `HomeFeed`) while keeping full catalog depth when catalog is small.

### C. Real-Time User Taste Profile & `ForYou` Ranking
1. **Auto-refresh taste profile:** Lower debounce to `2 minutes` or `>= 2 new signals`, and auto-recompute in `GetOrInitProfile` when missing or stale (`> 5 minutes`).
2. **Unified behavioral signals:** Combine:
   - Explicit likes (`liked_tracks`: weight `+5.0`)
   - Followed artists (`followed_artists`: weight `+4.5`)
   - Completed / repeated plays in `listening_history` (recency-decayed, replay bonus `+1.5` per repeat up to `+4.5`, short plays `< 15s` treated as weak/skip `0.0`)
   - Onboarding genres (`user_genres` / `OnboardingGenreIDs`: weight `+2.5` cold-start prior)
3. **Freshness & Novelty penalty:** Deprioritize (by `0.35x`, not hard-delete when catalog has 51 tracks!) tracks the user just played in their last 5 plays so `For You` surfaces **unheard or rediscovered** tracks first, then gracefully fills remaining slots if the catalog is small.
4. **Cover URL completeness:** Ensure every query in `recommendation/repository.go` includes `LEFT JOIN media_assets m_cover ON m_cover.id = t.cover_asset_id` and `COALESCE(NULLIF(t.cover_url, ''), NULLIF(al.cover_url, ''), m_cover.public_url)`.

### D. Frontend Discovery, Tracking & Guest Personalization (`frontend/`)
1. **Fix `playHomeTrack` shelf queueing (`useHome.ts`):** Always pass the full shelf `queueItems` to `player.setQueueAndPlay(mapToPlaybackTracks(queueItems), idx)` because `PlayerEngine.doPlay()` already resolves missing `streamUrl`s on-demand via `fetchTrack(track.id)`!
2. **Localized Persian Home Feed & Taste Explanations:** Localize `HomeFeedService` shelf titles/subtitles cleanly in `useHome.ts` (*«پیشنهاد ویژه برای شما»*, *«بر اساس علاقه شما به …»*, *«چون به … گوش دادید»*, *«محبوب در سبک‌های مورد علاقه شما»*) and deduplicate shelves so users don't see identical track lists stacked vertically.
3. **Guest Personalized Discovery:** When a guest plays tracks (tracked locally), automatically fetch `recsApi.getSimilar(lastPlayedTrackId)` in `useHome.ts` and display a personalized *«مشابه آهنگ‌هایی که شنیدید»* shelf on `PageHome.vue` even before login!
4. **Immediate Signal Feedback:** Refresh personalized home recommendations (`invalidateHome` / `fetchPersonalized(true)`) after liking a track or completing onboarding genres.
