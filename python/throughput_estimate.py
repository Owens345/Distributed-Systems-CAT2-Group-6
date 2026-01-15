from common import load_nodes
import json, random, math
from pathlib import Path

OUT = Path(__file__).resolve().parents[1] / "frontend" / "data" / "throughput_improvement.json"

def estimate(nodes, trials=2000, seed=21):
    random.seed(seed)
    base = []
    opt = []
    for _ in range(trials):
        # base effective throughput: penalize locks and packet loss
        t_base = 0.0
        t_opt = 0.0
        for n in nodes:
            loss = n.packet_loss_pct/100
            locks = n.locks_pct/100
            cpu = n.cpu_pct/100

            # baseline: heavier lock penalty, no batching, no adaptive replication
            eff_base = n.tx_per_sec * (1 - 0.9*locks) * (1 - 1.8*loss) * (1 - 0.25*cpu)

            # optimized (l–n): deadlock detection reduces lock penalty; comm batching reduces loss effect;
            # memory strategy reduces cpu pressure via backpressure
            eff_opt = n.tx_per_sec * (1 - 0.55*locks) * (1 - 1.0*loss) * (1 - 0.18*cpu)

            # sample noise
            eff_base *= random.uniform(0.92, 1.05)
            eff_opt *= random.uniform(0.95, 1.08)

            t_base += max(0, eff_base)
            t_opt += max(0, eff_opt)

        base.append(t_base)
        opt.append(t_opt)

    mean_base = sum(base)/len(base)
    mean_opt = sum(opt)/len(opt)
    improvement = (mean_opt - mean_base)/mean_base if mean_base > 0 else 0

    return {"mean_base_tps": round(mean_base,2), "mean_opt_tps": round(mean_opt,2), "improvement_pct": round(100*improvement,2)}

def main():
    nodes = load_nodes()
    out = estimate(nodes)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    OUT.write_text(json.dumps(out, indent=2))
    print("Wrote", OUT)

if __name__ == "__main__":
    main()
