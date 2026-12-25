# MUSE Native Android — API Integration

Base URL is configured via `BuildConfig.API_BASE_URL` (default: `https://music-three-coral.vercel.app/api/v1/`). Override at build time with `-PMUSE_API_BASE_URL=...`.

## Endpoints Used (Verified Against Go Backend)
- **Auth:** `POST auth/otp/request`, `POST auth/otp/resend`, `POST auth/otp/verify`, `POST auth/otp/complete`, `POST auth/refresh`, `POST auth/logout`, `GET auth/me`, `PUT users/me/profile`
- **Home:** `GET tracks/featured`, `GET tracks/new-releases`, `GET tracks/popular`, `GET home/recently-played`
- **Catalog:** `GET catalog/albums/{albumID}`, `GET catalog/albums/{albumID}/tracks`, `GET catalog/artists/{artistID}`, `GET catalog/artists/{artistID}/top-tracks`
- **Player & Lyrics:** `GET player/tracks/{id}`, `GET player/tracks/{id}/stream` (via Media3 OkHttpDataSource), `GET tracks/{trackId}/lyrics`
- **Search:** `GET search?q=...&limit=...`
- **Library:** `GET library/tracks`, `POST library/tracks/like`, `DELETE library/tracks/{trackId}/like`, `GET library/artists`, `POST library/artists/follow`, `DELETE library/artists/{artistId}/follow`
- **Playlists:** `GET playlists/me`, `GET playlists/{id}`, `POST playlists`, `POST playlists/{id}/tracks`, `DELETE playlists/{id}/tracks/{trackId}`
