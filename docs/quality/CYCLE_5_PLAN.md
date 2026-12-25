# MUSE Quality Cycle 5 Plan

> Date: 2026-12-25  
> Goal: Fix `C4-BUG-001` (`500` -> `403` on non-host party status update), resolve & verify `C4-GAP-001` (real WebSocket event delivery on `/api/v1/ws`), measure real event propagation latency, and close the remaining Cycle 4 live auth/playlist HTTP gaps.

## Verified Root Causes
- **`C4-BUG-001`:** `social/service.go` returned plain `fmt.Errorf` without status validation, and `social/party_room_handler.go` mapped every error to `500 Internal Server Error`.
- **`C4-GAP-001`:** `platform/ws/hub.go` requires clients to send `{"type":"subscribe","payload":"party:<id>"}` after WS handshake; additionally `Service.UpdatePartyStatus` did not emit `party.track_changed` when `track_id` was provided.
