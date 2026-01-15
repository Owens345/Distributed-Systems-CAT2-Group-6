# (g) Process/service allocation strategy

We treat each node i as a machine with capacity:
- cpu_headroom_i = 100 - cpu_pct
- mem_headroom_i = mem_gb - mem_reserved

We allocate processes to maximize committed_tx/sec subject to constraints:
- cpu_used_i <= cpu_headroom_i
- mem_used_i <= mem_headroom_i
- network constraints via throughput_mbps and packet loss penalty

Policy:
- Keep coordination-heavy processes on Core.
- Place latency-critical and stateless RPC handlers on Edge.
- Push analytics to Cloud.
- Use adaptive migration: if Edge2 omission rate increases, shift handlers to Edge1 and Core.

The Python simulator implements a greedy + local-search policy and outputs allocations and achieved throughput.
