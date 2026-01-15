from common import load_nodes
import json, math
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "risk_scores.json"

FAILURE_SEVERITY = {"Crash": 0.65, "Omission": 0.55, "Byzantine": 0.9}

def criticality(n):
    # heuristic: higher tx and more central layers are more critical
    layer_weight = {"Edge": 0.7, "Core": 1.0, "Cloud": 0.85}.get(n.layer, 0.8)
    return layer_weight * (0.6 + 0.4*(n.tx_per_sec/300))

def dependency_chain(n):
    # toy dependency: edges depend on cores; cores depend on cloud log
    if n.layer == "Core":
        return 0.9
    if n.layer == "Edge":
        return 0.75
    return 0.8

def risk_score(n):
    sev = FAILURE_SEVERITY.get(n.failure_type, 0.6)
    crit = criticality(n)
    chain = dependency_chain(n)
    load = 0.5*(n.cpu_pct/100) + 0.5*(n.locks_pct/100)
    return min(1.0, sev*0.35 + crit*0.35 + chain*0.20 + load*0.10)

def main():
    nodes = load_nodes()
    ranked=[]
    for n in nodes:
        ranked.append({
            "node": n.node,
            "layer": n.layer,
            "failure_type": n.failure_type,
            "risk": round(risk_score(n),4),
            "cpu_pct": n.cpu_pct,
            "locks_pct": n.locks_pct,
            "tx_per_sec": n.tx_per_sec,
        })
    ranked.sort(key=lambda x: x["risk"], reverse=True)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps({"ranked": ranked, "highest_risk": ranked[0]}, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
