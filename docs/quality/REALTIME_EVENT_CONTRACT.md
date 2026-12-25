# Realtime Event Contract (`party:<partyId>`)

- **Transport:** `gorilla/websocket` at `GET /api/v1/ws?ticket=<single-use-redis-ticket>`
- **Subscription Message (required after connect):** `{"type":"subscribe","payload":"party:<partyId>"}`
- **Ticket Issuance:** `POST /api/v1/ws/ticket` (Bearer auth, 60s TTL, atomic `GETDEL` single-use consumption).

## Verified Server -> Client Events (`backend/internal/modules/social/ws.go`)

| Event Type | Trigger | Payload Fields |
|---|---|---|
| `party.user_joined` | `POST /social/parties/:id/join` or `POST /social/parties` (host auto-join) | `{ user_id }` |
| `party.user_left` | `POST /social/parties/:id/leave` | `{ user_id }` |
| `party.status_changed` | `PUT /social/parties/:id/status` (`active` / `paused`) | `{ status }` |
| `party.track_changed` | `PUT /social/parties/:id/status` with non-empty `track_id` (added in Cycle 5) | `{ track_id, position_ms }` |
| `party.ended` | `PUT /social/parties/:id/status` (`ended`) | `{}` |
| `party.position` | `PartyBroadcaster.PositionUpdate` | `{ user_id, track_id, position_ms, paused, timestamp }` |
