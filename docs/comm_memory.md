# (n) Communication + memory management strategy minimizing latency

Comms:
- Edge batches and compresses RPC calls to Core to reduce message count.
- Core uses priority queues: commits > recovery > replication > analytics.
- Adaptive retransmit timers based on observed packet loss.

Memory:
- Cloud hosts read-mostly DSM cache; edges hold hot shards; core holds metadata + locks.
- Backpressure prevents memory blowups: when Cloud memory pressure rises, evict to disk and reduce analytics rate.

Upper bound:
Transaction completion time <= queue_delay + commit_rounds * RTT_core + replication_ack_delay
The simulator exposes queue_delay and RTT distributions.
