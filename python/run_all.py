from bottleneck_rank import main as bottleneck
from sim_allocation import main as allocation
from latency_contributor import main as latency
from pareto_analysis import main as pareto
from tx_bottlenecks import main as txb
from risk_scoring import main as risk
from failover_sim import main as failover
from throughput_estimate import main as thr

def main():
    bottleneck()
    allocation()
    latency()
    pareto()
    txb()
    risk()
    failover()
    thr()
    print("All outputs generated in frontend/data/")

if __name__ == "__main__":
    main()
