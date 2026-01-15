JKUAT ICS 2403 CAT 2 . Full Code Bundle + Simple Frontend
=========================================================

This project is a runnable reference implementation that maps directly to the CAT 2 tasks (a–t).

What you get
------------
1) Java simulation (Maven) modeling nodes, services/events, async message passing, failures, RPC, transaction commits, recovery, and deadlock detection.
2) Python simulations for dynamic process allocation/load balancing, failure injection, redundancy/failover, Pareto trade-off analysis, bottleneck ranking, risk scoring, and throughput improvement estimation.
3) A simple static frontend (HTML/JS) that visualizes outputs produced by the Python scripts.

Quick start
-----------
Prereqs:
- Java 17+ (or 11+ should work)
- Maven
- Python 3.10+

1) Run Python analyses (generates JSON in frontend/data):
   cd python
   python -m venv .venv
   # activate venv (windows: .venv\Scripts\activate)
   source .venv/bin/activate
   pip install -r requirements.txt
   python run_all.py

2) Open the frontend:
   - Option A (recommended): run a tiny webserver so fetch() works.
     cd frontend
     python -m http.server 8000
     open http://localhost:8000
   - Option B: open index.html directly (some browsers block local fetch).

3) Run Java simulation:
   cd java
   mvn -q test
   mvn -q exec:java

Mapping to CAT tasks
--------------------
(a) docs/architecture.md (formal reasoning + placement + control flow)
(b) java/src/main/java/... (node models, services, message passing, failures)
(c) python/bottleneck_rank.py (multi-metric + non-linear interaction ranking)
(d) docs/fault_tolerance.md + java failure handling (crash/omission/byzantine)
(e) python/sim_allocation.py (throughput optimization under CPU/mem constraints)
(f) python/latency_contributor.py (end-to-end latency contributor under (e))
(g) docs/allocation_strategy.md + python/sim_allocation.py (policy)
(h) python/sim_allocation.py (dynamic allocation + migration + failure injection)
(i) docs/replication_naming.md + java replication + python failover sim
(j) python/pareto_analysis.py (Pareto frontier + recommended params)
(k) python/tx_bottlenecks.py (locks + resource usage + contention)
(l) java consensus/commit protocol: Hybrid Fast-Path 3PC + PBFT-style quorum
(m) java deadlock module: wait-for graph + cycle detection + resolution
(n) docs/comm_memory.md (latency-minimizing comm + memory strategy + bounds)
(o) python/throughput_estimate.py (stochastic / worst-case estimate)
(p) python/risk_scoring.py (risk scores with failure type + criticality + chains)
(q) python/failover_sim.py (redundancy/replication/automated failover)
(r) docs/access_control_replication.md (state mgmt + correctness notes)
(s) docs/integration.md (carrier-grade integrated view)
(t) docs/tradeoffs.md (multi-dimensional critique)

Notes
-----
- This is a “teaching-grade” implementation: it is runnable, testable, and readable.
- Where the CAT asks for “formal proofs”, the docs include proof sketches and clear bounds,
  and the simulation code provides validation hooks.

Source
------
Dataset and task statement copied from the provided CAT PDF.
