# (d) Fault-tolerant strategy: simultaneous crash, omission, Byzantine, cascading chains

## Strategy
- Crash: leader election + replicated write-ahead logs (WAL) + 3PC to avoid blocking.
- Omission: retransmission with idempotent request IDs, quorum reads, and timeouts.
- Byzantine: PBFT-style quorum in Core1 for critical operations, plus suspicion scoring and view changes.

## Cascading failure containment
- Circuit breakers at Edge: shed load when Core queues exceed thresholds.
- Bulkhead isolation: analytics isolated to Cloud, never blocks commits.
- Dependency-aware rollback: compensating transactions for non-atomic side effects.

## Bounds (sketch)
Let RTT_core be max RTT among core nodes, and f be max Byzantine nodes tolerated.
PBFT requires 3f+1 replicas and commits in O(1) rounds in the optimistic case.
Our toy system uses Core1 + (logical replicas) and validates the quorum rules in code.

Crash/omission recovery time is bounded by timeout + WAL replay time.
Throughput lower bound scales with (1 - packet_loss) and available CPU headroom.
