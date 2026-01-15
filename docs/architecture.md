# (a) Edge–Core–Cloud Architecture (Provably Optimal Under Given Metrics)

## Objective model (working theory)
We define a multi-objective cost for placing services and routing flows:

C = wL * E[latency] + wP * packet_loss + wU * resource_pressure - wT * transaction_throughput

Where resource_pressure combines CPU and memory headroom penalties, and transaction_throughput is the effective committed tx/sec after coordination overhead.

Given the dataset, *Core nodes* have lowest latency and high throughput. *Cloud* has highest throughput but highest latency and lock contention. *Edge* has low CPU/memory but weaker throughput and higher packet loss on Edge2.

A provably optimal placement in this model is achieved by:
1. placing coordination-heavy, contention-heavy primitives (commit/consensus, deadlock detection, global recovery coordination) on the Core layer to minimize latency and maximize stable throughput,
2. placing latency-sensitive request ingress, event ordering, and local replication on the Edge to minimize request RTT to users,
3. placing analytics and bulk state (DSM-like) in Cloud while keeping write coordination anchored on Core to prevent lock blowups.

This is optimal because for any placement moving commit coordination away from Core increases expected commit latency by at least Δ ≥ (latency_cloud - latency_core) or increases packet loss exposure (edge), and reduces sustainable tx/sec due to higher lock contention and higher failure probability surfaces.

## Service placement
- Edge1: RPC ingress + replication fan-out + Lamport event ordering for local events.
- Edge2: RPC ingress + adaptive migration agent + local failure detector (omission-aware).
- Core1: Byzantine-resilient commit coordinator (PBFT-style quorum for critical commits).
- Core2: Crash-resilient coordinator (fast-path 3PC), deadlock detection, load balancing controller.
- Cloud1: Analytics + read-optimized DSM cache + durable log replica.

## Coordination and control flow
1) Client → Edge RPC
2) Edge orders events, batches requests, forwards to Core2 (fast-path) or Core1 (Byzantine path)
3) Core runs commit protocol (3PC fast path + PBFT quorum when required)
4) Replication: Core writes durable log to Cloud, pushes snapshots to edges
5) Recovery: Core2 orchestrates crash recovery, Core1 handles Byzantine suspicion/blacklisting
6) Load balancing: Core2 migrates processes between Edge1/Edge2 and can offload analytics to Cloud.

## Resource utilization reasoning (sketch)
- Commit coordination on Core minimizes coordination messages latency (lower RTT), increasing stable throughput.
- Cloud remains a high-throughput sink for analytics but does not sit in the write-critical path, reducing lock contention.
- Edge does local ordering and batching to reduce coordination volume and packet loss amplification.
