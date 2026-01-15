# (t) Trade-offs critique (reliability, latency, throughput, utilization, scalability, maintainability)

Reliability vs latency:
- PBFT increases reliability under Byzantine faults but adds rounds/overhead.
- Fast-path 3PC is low-latency but needs crash assumptions.

Throughput vs consistency:
- Strong consistency reduces parallelism via locks/coordination.
- Mitigation: shard state, reduce lock granularity, use read caches.

Resource utilization vs resilience:
- More replicas and logs cost CPU/memory.
- Adaptive replication levels (scale down during calm periods) helps.

Maintainability:
- Clean separation: data plane (RPC/replication) vs control plane (balancing/recovery).
- Observability hooks in both Java and Python for simulation and debugging.
