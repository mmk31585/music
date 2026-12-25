# Realtime Authorization Report (Cycle 5)

Fixed sentinel error mapping in `backend/internal/modules/social/service.go` (`ErrInvalidPartyID`, `ErrPartyNotFound`, `ErrNotPartyHost`, `ErrInvalidPartyStatus`) and `backend/internal/modules/social/party_room_handler.go`.

## Live HTTP Matrix (`PUT /api/v1/social/parties/:id/status`)

| Actor / Case | Expected | Actual |
|---|---|---|
| Host (authorized) | `200` | **200** |
| Participant (non-host) | `403` | **403** (`C4-BUG-001` fixed!) |
| Unauthenticated | `401` | **401** |
| Missing party UUID | `404` | **404** |
| Invalid status string (`bogus_state`) | `400` | **400** |
| Invalid UUID (`not-a-uuid`) | `400` | **400** |
| Reused WS ticket | `401` | **401** |

**Status: `C4-BUG-001` FIXED & VERIFIED.**
