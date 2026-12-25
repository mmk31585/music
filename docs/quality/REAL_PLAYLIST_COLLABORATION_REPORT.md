# Real Playlist & Collaboration Report (Cycle 5)

Executed against real Go API (`127.0.0.1:18080`) + real PostgreSQL `muse_test` with 3 authenticated users:

| Action | HTTP Status | Expected |
|---|---|---|
| Owner create private playlist (`{ name, description, is_public: false }`) | **201** | `201` |
| Owner edit playlist (`PUT /playlists/:id`) | **200** | `200` |
| Owner add track 1 | **201** | `201` |
| Owner add duplicate track 1 | **409** | `409 Conflict` |
| Owner add track 2 | **201** | `201` |
| Owner enable collaborative (`PUT /:id/collaborative`) | **200** | `200` |
| Outsider read private playlist | **403** | `403 Forbidden` |
| Outsider add track | **403** | `403 Forbidden` |
| Outsider delete playlist | **403** | `403 Forbidden` |
| Owner delete playlist | **200** | `200` |
