from common import load_nodes
import json, random, math
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "pareto.json"

def config_eval(cfg, nodes):
    # cfg: knobs for (replication_factor, batch_size, pbft_mode)
    rf = cfg["replication_factor"]
    bs = cfg["batch_size"]
    pbft = cfg["pbft_mode"]

    # Throughput: scale by batching and reduce by replication overhead and pbft overhead
    base_tps = sum(n.tx_per_sec for n in nodes)
    tps = base_tps * (1 + 0.15*math.log2(bs)) * (1 - 0.07*(rf-1)) * (0.88 if pbft else 1.0)

    # Latency: increases with rf and pbft, decreases slightly with batching (amortized)
    base_lat = sum(n.latency_ms for n in nodes)/len(nodes)
    lat = base_lat * (1 + 0.10*(rf-1) + (0.18 if pbft else 0.0)) * (1 - 0.03*math.log2(bs))

    # Clamp
    return {"throughput": max(1, tps), "latency": max(1, lat)}

def pareto_front(points):
    # minimize latency, maximize throughput
    front = []
    for p in points:
        dominated = False
        for q in points:
            if (q["throughput"] >= p["throughput"] and q["latency"] <= p["latency"]) and                (q["throughput"] > p["throughput"] or q["latency"] < p["latency"]):
                dominated = True
                break
        if not dominated:
            front.append(p)
    front.sort(key=lambda x: x["latency"])
    return front

def main():
    nodes = load_nodes()
    points = []
    for rf in [1,2,3]:
        for bs in [1,2,4,8,16]:
            for pbft in [False, True]:
                cfg = {"replication_factor": rf, "batch_size": bs, "pbft_mode": pbft}
                m = config_eval(cfg, nodes)
                points.append({**cfg, "throughput": round(m["throughput"],2), "latency": round(m["latency"],2)})

    front = pareto_front(points)
    # Recommend a knee point: maximize throughput/latency ratio
    best = max(front, key=lambda p: p["throughput"]/p["latency"])
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"points": points, "pareto_front": front, "recommended": best}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
