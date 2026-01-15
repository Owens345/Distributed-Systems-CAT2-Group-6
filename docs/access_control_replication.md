# (r) Replication + access control for distributed files/state

Mechanism:
- Per-object ACLs (role-based) enforced at the Core (policy decision point).
- Capability tokens (short-lived) issued to edges for fast-path reads.
- Writes require Core-mediated commit with quorum.

Correctness sketch:
- Byzantine: Core1 validates commit certificates; invalid signatures are rejected.
- Omission: tokens expire; clients retry; quorum reads ensure availability.
- Atomicity: commit protocol ensures either all replicas apply or none.
