from common import load_nodes
import json, math
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "latency_contributor.json"

FAILURE_PRIOR = {"Crash": 0.12, "Omission": 0.10, "Byzantine": 0.06}

def conditional_failure_prob(n):
    # Working model: higher CPU + higher locks -> higher conditional failure probability
    base = FAILURE_PRIOR.get(n.failure_type, 0.08)
    cpu = n.cpu_pct / 100
    locks = n.locks_pct / 100
    loss = n.packet_loss_pct / 100
    return min(0.6, base * (1 + 1.1*cpu + 1.2*locks + 0.8*loss))

def end_to_end_latency(n):
    # Base latency amplified by packet loss and failure risk (retries/timeouts)
    loss = n.packet_loss_pct / 100
    p_fail = conditional_failure_prob(n)
    retry_factor = 1 + 2.5*loss + 1.8*p_fail
    return n.latency_ms * retry_factor

def main():
    nodes = load_nodes()
    scored = []
    for n in nodes:
        scored.append({
            "node": n.node,
            "layer": n.layer,
            "base_latency_ms": n.latency_ms,
            "cond_fail_prob": round(conditional_failure_prob(n), 4),
            "e2e_latency_ms": round(end_to_end_latency(n), 2),
            "cpu_pct": n.cpu_pct,
            "locks_pct": n.locks_pct,
            "packet_loss_pct": n.packet_loss_pct,
            "tx_per_sec": n.tx_per_sec
        })
    scored.sort(key=lambda x: x["e2e_latency_ms"], reverse=True)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"ranked": scored, "highest": scored[0]}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
