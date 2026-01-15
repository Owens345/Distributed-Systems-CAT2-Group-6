from common import load_nodes, norm
import json
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "tx_bottlenecks.json"

def main():
    nodes = load_nodes()
    stats = {
        "locks_min": min(n.locks_pct for n in nodes), "locks_max": max(n.locks_pct for n in nodes),
        "cpu_min": min(n.cpu_pct for n in nodes), "cpu_max": max(n.cpu_pct for n in nodes),
        "tx_min": min(n.tx_per_sec for n in nodes), "tx_max": max(n.tx_per_sec for n in nodes),
        "mem_min": min(n.memory_gb for n in nodes), "mem_max": max(n.memory_gb for n in nodes),
    }
    out=[]
    for n in nodes:
        locks = norm(n.locks_pct, stats["locks_min"], stats["locks_max"])
        cpu = norm(n.cpu_pct, stats["cpu_min"], stats["cpu_max"])
        tx = 1 - norm(n.tx_per_sec, stats["tx_min"], stats["tx_max"])
        mem = norm(n.memory_gb, stats["mem_min"], stats["mem_max"])
        score = 0.42*locks + 0.30*cpu + 0.22*tx + 0.06*(1-mem)
        out.append({"node": n.node, "layer": n.layer, "score": round(score,4), "locks_pct": n.locks_pct, "cpu_pct": n.cpu_pct, "tx_per_sec": n.tx_per_sec})
    out.sort(key=lambda x: x["score"], reverse=True)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"ranked": out, "top_nodes": out[:3]}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
