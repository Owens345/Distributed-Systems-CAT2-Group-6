import json, math, random
from dataclasses import dataclass
from pathlib import Path
from typing import Dict, List, Tuple

DATA_PATH = Path(__file__).resolve().parents[1] / "data" / "dataset.json"

@dataclass
class Node:
    node: str
    layer: str
    latency_ms: int
    throughput_mbps: int
    packet_loss_pct: float
    cpu_pct: int
    memory_gb: float
    tx_per_sec: int
    locks_pct: int
    failure_type: str
    services: List[str]

def load_nodes() -> List[Node]:
    rows = json.loads(DATA_PATH.read_text())
    return [Node(**r) for r in rows]

def norm(x, lo, hi):
    if hi == lo:
        return 0.0
    return (x - lo) / (hi - lo)

def sigmoid(z):
    return 1 / (1 + math.exp(-z))
