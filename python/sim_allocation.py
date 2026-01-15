from common import load_nodes, norm, sigmoid
import json, random, math
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "allocation.json"

# Process types with (cpu, mem, base_tps) and affinity
PROCESSES = {
    "RPC_HANDLER": {"cpu": 8, "mem": 0.6, "base_tps": 55, "pref": ["Edge", "Core"]},
    "EVENT_ORDERING": {"cpu": 5, "mem": 0.4, "base_tps": 35, "pref": ["Edge"]},
    "COMMIT_COORD": {"cpu": 14, "mem": 1.2, "base_tps": 120, "pref": ["Core"]},
    "DEADLOCK_DETECT": {"cpu": 7, "mem": 0.5, "base_tps": 25, "pref": ["Core"]},
    "RECOVERY_ORCH": {"cpu": 6, "mem": 0.5, "base_tps": 20, "pref": ["Core"]},
    "ANALYTICS": {"cpu": 12, "mem": 1.5, "base_tps": 80, "pref": ["Cloud"]},
    "DSM_CACHE": {"cpu": 6, "mem": 2.0, "base_tps": 40, "pref": ["Cloud", "Core"]},
}

def headroom(n):
    return {"cpu": max(0, 100 - n.cpu_pct), "mem": max(0.0, n.memory_gb - 1.0)}  # reserve 1GB

def effective_tps(proc, n):
    # Penalize by latency, loss, and locks; reward by throughput
    lat_pen = 1.0 - 0.012 * (n.latency_ms)
    loss_pen = 1.0 - (n.packet_loss_pct / 100.0) * 2.0
    lock_pen = 1.0 - 0.9 * (n.locks_pct / 100.0)
    thr_boost = 0.7 + 0.3 * (n.throughput_mbps / 1250)

    layer_bonus = 1.08 if n.layer in proc["pref"] else 0.92
    return max(0.0, proc["base_tps"] * lat_pen * loss_pen * lock_pen * thr_boost * layer_bonus)

def allocate(nodes):
    # Greedy initial placement
    alloc = {n.node: [] for n in nodes}
    hr = {n.node: headroom(n) for n in nodes}

    for pname, p in PROCESSES.items():
        # choose best node given constraints
        best = None
        best_val = -1
        for n in nodes:
            if hr[n.node]["cpu"] >= p["cpu"] and hr[n.node]["mem"] >= p["mem"]:
                val = effective_tps(p, n)
                if val > best_val:
                    best_val = val
                    best = n
        if best:
            alloc[best.node].append(pname)
            hr[best.node]["cpu"] -= p["cpu"]
            hr[best.node]["mem"] -= p["mem"]

    return alloc

def simulate_dynamic(nodes, steps=50, seed=7):
    random.seed(seed)
    alloc = allocate(nodes)

    # dynamic traffic multiplier and failure injection
    history = []
    for t in range(steps):
        traffic = 0.8 + 0.7 * abs(math.sin(t/7))
        # inject a failure with small probability
        failed = None
        if random.random() < 0.06:
            failed = random.choice(nodes).node

        # compute throughput under current alloc
        total_tps = 0.0
        node_tps = {}
        for n in nodes:
            if failed == n.node:
                node_tps[n.node] = 0.0
                continue
            tps = 0.0
            for pname in alloc.get(n.node, []):
                tps += effective_tps(PROCESSES[pname], n)
            # scale by node tx capacity
            cap = n.tx_per_sec
            node_tps[n.node] = min(cap, tps) * traffic
            total_tps += node_tps[n.node]

        # adaptive migration: if a node fails or its tps < threshold, move one process to best node
        if failed:
            # move processes off failed node
            procs = alloc.get(failed, [])
            alloc[failed] = []
            for pname in procs:
                # re-place to best node
                best = max([n for n in nodes if n.node != failed], key=lambda nn: effective_tps(PROCESSES[pname], nn))
                alloc[best.node].append(pname)

        history.append({"t": t, "traffic": round(traffic,3), "failed": failed, "total_tps": round(total_tps,2), "node_tps": {k: round(v,2) for k,v in node_tps.items()}})

    return alloc, history

def main():
    nodes = load_nodes()
    final_alloc, history = simulate_dynamic(nodes)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"final_allocation": final_alloc, "history": history}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
