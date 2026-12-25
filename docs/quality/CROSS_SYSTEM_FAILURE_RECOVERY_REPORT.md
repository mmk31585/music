# Cross-System Failure Recovery Report (Cycle 6)

- **S3 `503 ServiceUnavailable` & `404 NoSuchKey`:** Verified in `TestS3Storage_HTTPContract` (`s3_contract_test.go`) — errors propagate cleanly without panics.
- **Redis Rate Limiter on `/auth/refresh`:** Engaged cleanly with HTTP `429` during rapid sequential refresh/replay requests.
- **Token-Family Revocation:** Replay beyond the `2s` grace window returned `401` and revoked the successor session's access token (`401`).
- **Session Isolation:** Logging out Session A returned `401` for Session A while Session B remained active (`200`).
