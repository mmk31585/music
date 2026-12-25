# Storage Failure & Recovery Report (Cycle 7)

- **Injected `503 ServiceUnavailable` on S3 server (`/__admin/fault?mode=503`):**
  - Go API did **not** crash and did **not** leak storage credentials (`secretInOutageBody: false`).
  - Returned HTTP **`404`** (logged as **`C7-FIND-001`**: upstream storage `503` is mapped to `404` rather than `502`/`503`).
- **Recovery (`/__admin/fault?mode=ok`):**
  - Immediate next Range request succeeded with **HTTP `206`**.
