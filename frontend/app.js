async function loadJSON(path) {
  const res = await fetch(path, { cache: "no-store" });
  if (!res.ok) throw new Error(`Failed to load ${path}`);
  return res.json();
}

function barChart(ctx, labels, values, title) {
  return new Chart(ctx, {
    type: "bar",
    data: { labels, datasets: [{ label: title, data: values }] },
    options: { responsive: true, maintainAspectRatio: false, plugins: { legend: { display: false } } }
  });
}

function lineChart(ctx, labels, values, title) {
  return new Chart(ctx, {
    type: "line",
    data: { labels, datasets: [{ label: title, data: values, tension: 0.25 }] },
    options: { responsive: true, maintainAspectRatio: false }
  });
}

function scatterChart(ctx, points, title) {
  return new Chart(ctx, {
    type: "scatter",
    data: { datasets: [{ label: title, data: points }] },
    options: { responsive: true, maintainAspectRatio: false,
      scales: { x: { title: { display: true, text: "Latency (ms)" } },
                y: { title: { display: true, text: "Throughput (tps)" } } } }
  });
}

(async function main() {
  try {
    const bottlenecks = await loadJSON("./data/bottlenecks.json");
    const ranked = bottlenecks.ranked.slice(0, 5);
    barChart(document.getElementById("bottlenecksChart"), ranked.map(r => r.node), ranked.map(r => r.score), "Bottleneck score");
    document.getElementById("bottlenecksText").textContent = JSON.stringify(ranked, null, 2);

    const latency = await loadJSON("./data/latency_contributor.json");
    const lrank = latency.ranked;
    barChart(document.getElementById("latencyChart"), lrank.map(r => r.node), lrank.map(r => r.e2e_latency_ms), "E2E latency (ms)");
    document.getElementById("latencyText").textContent = JSON.stringify(latency.highest, null, 2);

    const pareto = await loadJSON("./data/pareto.json");
    const pts = pareto.points.map(p => ({ x: p.latency, y: p.throughput }));
    scatterChart(document.getElementById("paretoChart"), pts, "Configs");
    document.getElementById("paretoText").textContent = JSON.stringify(pareto.recommended, null, 2);

    const risk = await loadJSON("./data/risk_scores.json");
    const top = risk.ranked.slice(0, 5);
    barChart(document.getElementById("riskChart"), top.map(r => r.node), top.map(r => r.risk), "Risk score");
    document.getElementById("riskText").textContent = JSON.stringify(top, null, 2);

    const alloc = await loadJSON("./data/allocation.json");
    const hist = alloc.history;
    lineChart(document.getElementById("tpsChart"), hist.map(h => h.t), hist.map(h => h.total_tps), "Total TPS");
    document.getElementById("allocText").textContent = JSON.stringify({ final_allocation: alloc.final_allocation, last_step: hist[hist.length-1] }, null, 2);

  } catch (err) {
    console.error(err);
    document.body.insertAdjacentHTML("beforeend", `<pre style="padding:14px;color:#ffb4b4">Error: ${err.message}\nRun python/run_all.py then reload.</pre>`);
  }
})();
