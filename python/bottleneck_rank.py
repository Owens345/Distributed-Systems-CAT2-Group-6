from common import load_nodes, norm, sigmoid
import json
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "bottlenecks.json"

def score(n, stats):
    # Multi-metric with non-linear interactions:
    # - latency, packet loss, locks, cpu pressure increase bottleneck score
    # - throughput and tx capacity reduce it
    lat = norm(n.latency_ms, stats["lat_min"], stats["lat_max"])
    loss = norm(n.packet_loss_pct, stats["loss_min"], stats["loss_max"])
    locks = norm(n.locks_pct, stats["locks_min"], stats["locks_max"])
    cpu = norm(n.cpu_pct, stats["cpu_min"], stats["cpu_max"])
    thr = norm(n.throughput_mbps, stats["thr_min"], stats["thr_max"])
    tx = norm(n.tx_per_sec, stats["tx_min"], stats["tx_max"])
    mem = norm(n.memory_gb, stats["mem_min"], stats["mem_max"])

    # Interaction: high locks + high cpu amplifies queueing.
    interaction = sigmoid(6*(locks*cpu - 0.25))

    # Cloud latency dominates end-to-end if in critical path; penalize cloud latency.
    layer_penalty = 0.15 if n.layer.lower() == "cloud" else 0.0

    # Bottleneck score in [0, 1] roughly
    s = 0.30*lat + 0.20*loss + 0.22*locks + 0.18*cpu + 0.10*interaction + layer_penalty
    s -= 0.12*thr + 0.10*tx + 0.03*mem
    return max(0.0, min(1.0, s))

def main():
    nodes = load_nodes()
    stats = {
        "lat_min": min(n.latency_ms for n in nodes), "lat_max": max(n.latency_ms for n in nodes),
        "thr_min": min(n.throughput_mbps for n in nodes), "thr_max": max(n.throughput_mbps for n in nodes),
        "loss_min": min(n.packet_loss_pct for n in nodes), "loss_max": max(n.packet_loss_pct for n in nodes),
        "cpu_min": min(n.cpu_pct for n in nodes), "cpu_max": max(n.cpu_pct for n in nodes),
        "mem_min": min(n.memory_gb for n in nodes), "mem_max": max(n.memory_gb for n in nodes),
        "tx_min": min(n.tx_per_sec for n in nodes), "tx_max": max(n.tx_per_sec for n in nodes),
        "locks_min": min(n.locks_pct for n in nodes), "locks_max": max(n.locks_pct for n in nodes),
    }

    ranked = []
    for n in nodes:
        ranked.append({
            "node": n.node,
            "layer": n.layer,
            "score": round(score(n, stats), 4),
            "latency_ms": n.latency_ms,
            "throughput_mbps": n.throughput_mbps,
            "packet_loss_pct": n.packet_loss_pct,
            "cpu_pct": n.cpu_pct,
            "memory_gb": n.memory_gb,
            "tx_per_sec": n.tx_per_sec,
            "locks_pct": n.locks_pct,
        })

    ranked.sort(key=lambda x: x["score"], reverse=True)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"ranked": ranked}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
