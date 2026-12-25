# Realtime Reconnection Report (Cycle 5)

## Verified Live Behavior

1. Participant B connected over `/api/v1/ws?ticket=...` and received `5` live events.
2. Participant B disconnected abruptly (`wsB.ws.close()`).
3. Host A updated party status to `paused` while B was offline.
4. Participant B opened a new WS connection with a fresh single-use ticket (`reconnectMs: 5.3ms`), re-subscribed to `party:<partyId>`, and fetched `GET /api/v1/social/parties/:id`.
5. **Recovered authoritative state:** `status: "paused"`.
6. Subsequent live events (`party.user_left`, `party.ended`) were delivered cleanly to B (`typesB_after_rc`).
