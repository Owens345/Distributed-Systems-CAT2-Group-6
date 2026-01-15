from common import load_nodes
import json, random
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "failover.json"

def simulate(nodes, steps=40, seed=11):
    random.seed(seed)
    # Replication groups (toy): core+cloud for durability; edge caches.
    replicas = {
        "core_log": ["Core2", "Cloud1"],
        "byz_guard": ["Core1", "Core2"],
        "edge_cache": ["Edge1", "Edge2"],
    }

    alive = {n.node: True for n in nodes}
    timeline = []
    for t in range(steps):
        # multi-node failure + partitions
        events=[]
        if random.random() < 0.12:
            k = random.choice(list(alive.keys()))
            alive[k] = False
            events.append(f"FAIL:{k}")
        if random.random() < 0.07:
            k = random.choice(list(alive.keys()))
            alive[k] = True
            events.append(f"RECOVER:{k}")

        # evaluate availability of core log service
        core_log_up = any(alive[n] for n in replicas["core_log"])
        byz_guard_up = sum(1 for n in replicas["byz_guard"] if alive[n]) >= 1
        edge_cache_up = any(alive[n] for n in replicas["edge_cache"])

        availability = {
            "core_log": core_log_up,
            "byz_guard": byz_guard_up,
            "edge_cache": edge_cache_up,
        }

        # Automated failover: if Core2 down but Cloud1 up, promote Cloud1 as read-only coordinator
        action=None
        if not alive["Core2"] and alive["Cloud1"]:
            action="PROMOTE_CLOUD_READONLY"
        if not alive["Edge2"] and alive["Edge1"]:
            action="SHIFT_EDGE_TRAFFIC_TO_EDGE1"

        timeline.append({"t": t, "events": events, "alive": alive.copy(), "availability": availability, "action": action})

    return {"replicas": replicas, "timeline": timeline}

def main():
    nodes = load_nodes()
    out = simulate(nodes)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(out, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
