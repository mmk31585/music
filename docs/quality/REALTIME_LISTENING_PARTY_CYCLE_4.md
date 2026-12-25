# Realtime Listening Party Report (Cycle 4)

Executed against the real Go API (`127.0.0.1:18080`), real PostgreSQL `muse_test` (`:55432`), real Redis (`:56379`), and 3 real `WebSocket` connections (Node 26 built-in `WebSocket`).

## Measured Connection & Ticket Results

| Metric | Measured Value |
|---|---|
| WS Connect Latency (`POST /ws/ticket` -> `open`) | **A: `10ms`, B: `5ms`, C: `5ms`** |
| Single-use ticket reuse (`GET /api/v1/ws?ticket=...`) | **HTTP `401`** (rejected atomically via Redis `GETDEL`) |
| Reconnect Latency (User B) | **`6ms`** |
| `POST /api/v1/social/parties` | **HTTP `201`** (`partyId: "ca0c1b96-5531-4f85-85cd-c35fb06ffd3c"`) |
| `POST /api/v1/social/parties/:id/join` (B & C) | **HTTP `200`, `200`** |
| `PUT /api/v1/social/parties/:id/status` (Host update track) | **HTTP `200`** |
| `PUT /api/v1/social/parties/:id/status` (Non-host User B) | **HTTP `500`** (**BUG `C4-BUG-001`** — should be `403 Forbidden`) |
| `GET /api/v1/social/parties/:id` (recovery after reconnect) | **HTTP `200`** |
| `PUT /api/v1/social/parties/:id/status` (Host end) | **HTTP `200`** |
| DB state (`psql`) | `status = 'ended'`, `current_track_id = '33333333-...-3332'`, `participants = 3` |

## Real-Time Event Propagation Finding (`C4-GAP-001`)

- **Events received on `/api/v1/ws` during `PUT /social/parties/:id/status`:** **`eventsA: 0, eventsB: 0, eventsC: 0`**.
- Party state persisted correctly in PostgreSQL and recovered via `GET /social/parties/:id`, but no WebSocket broadcast frame was emitted on the `/api/v1/ws` channel during the status/track update.
