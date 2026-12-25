# Media Performance Report (Cycle 7)

Measured on local loopback (`127.0.0.1:18080` -> `STORAGE_DRIVER=s3` -> `127.0.0.1:19000`):

- **Workload:** `30` concurrent `Range: bytes=0-4095` requests across small (`48 KB`) & large (`240 KB`) tracks
- **Success / Failure:** **`30 / 30` OK (`0` failures)**
- **Throughput:** **`546.6 req/s`**
- **Latency p50:** **`37.67ms`**
- **Latency p95:** **`52.36ms`**
- **Latency p99:** **`52.40ms`**

*Local loopback benchmark; not a production capacity claim.*
