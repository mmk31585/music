# Realtime Listening Party Report (Cycle 3)

## Discovered Realtime Architecture

- **Transport:** `gorilla/websocket` (real WebSocket, NOT polling).
- **Primary Endpoints (`backend/internal/app/routes.go` & `internal/modules/realtime/routes.go`):**
  - `POST /api/v1/ws/ticket` (authenticated) -> issues a single-use Redis ticket (60s TTL)
  - `GET /api/v1/ws?ticket=...` -> atomically consumes ticket via Redis `GETDEL`, upgrades to WebSocket
  - `POST /api/v1/realtime/ticket` + `GET /api/v1/realtime/ws` -> device/realtime ticket WS channel
- **Listening Party REST Endpoints (`backend/internal/modules/social/routes.go`):**
  - `GET /api/v1/social/parties`, `GET /api/v1/social/parties/:id` (public read)
  - `POST /api/v1/social/parties`, `PUT /api/v1/social/parties/:id/status`, `POST /api/v1/social/parties/:id/join`, `POST /api/v1/social/parties/:id/leave` (authenticated)

## Verification Results

- `go test -race -count=1 ./internal/modules/realtime/...`: **PASS** (`9.207s`, includes `miniredis` ticket/presence/WS isolation tests).
- `go test -race -count=1 ./internal/modules/social/...`: **PASS** (`1.068s`).
- Live 3-user WebSocket propagation latency measurement remains pending staging/authenticated OTP harness completion.
