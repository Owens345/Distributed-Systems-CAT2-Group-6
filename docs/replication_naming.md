# (i) Replication, migration, naming for availability + strong consistency

Replication:
- WAL replicated Core→Cloud (durable) and Core→Edge (read cache).
- Writes use quorum/commit protocol. Reads use quorum reads with version vectors.

Naming:
- Consistent hashing ring for service instances.
- Indirection via logical service IDs so migration does not break clients.

Migration:
- Pre-copy state for soft migration, finalize with a short stop-the-world phase.
- Use idempotent event IDs, and replay missed events after move.

Consistency:
- Commit protocol provides atomicity for transactional updates.
- Versioned state + monotonic reads prevent stale reads during migration.
