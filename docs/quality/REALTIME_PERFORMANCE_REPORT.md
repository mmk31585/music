# Realtime Performance Report (Cycle 5)

Measured with monotonic `performance.now()` on local loopback (`127.0.0.1:18080`, PostgreSQL `:55432`, Redis `:56379`) across **3 subscribed clients × 10 host status updates = 30 deliveries**:

| Metric | Measured Value |
|---|---|
| WS Handshake + Ticket Latency | A: **`10.92ms`**, B: **`7.78ms`**, C: **`6.13ms`** |
| WS Reconnect Latency (User B) | **`5.30ms`** |
| Delivery Success Rate | **`30 / 30` (100%, 0 drops)** |
| End-to-End Event Propagation **p50** | **`3.44ms`** |
| End-to-End Event Propagation **p95** | **`6.74ms`** |
| End-to-End Event Propagation **p99** | **`6.76ms`** |

*Note: Local loopback benchmark; production WAN latency will be higher.*
