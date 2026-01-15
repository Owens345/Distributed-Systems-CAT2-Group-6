import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class NetworkSimulator {
    private final Map<String, Node> nodes = new HashMap<>();
    private final PriorityQueue<Scheduled> queue = new PriorityQueue<>(Comparator.comparingLong(s -> s.deliverAtMs));
    private long nowMs = 0;

    private record Scheduled(long deliverAtMs, Message msg) {}

    public void register(Node n) { nodes.put(n.id(), n); }

    public Node node(String id) { return nodes.get(id); }

    public void send(Message msg) {
        Node to = nodes.get(msg.to);
        if (to == null) return;

        // Async delay (base latency + jitter)
        int base = to.metrics().latencyMs;
        int jitter = ThreadLocalRandom.current().nextInt(0, 6);
        long deliverAt = nowMs + base + jitter;

        // Packet loss simulation (omission)
        double lossProb = to.metrics().packetLossPct / 100.0;
        if (ThreadLocalRandom.current().nextDouble() < lossProb) {
            log("DROPPED " + msg.type + " " + msg.id + " to " + msg.to);
            return;
        }
        queue.add(new Scheduled(deliverAt, msg));
    }

    public void stepUntil(long targetMs) {
        while (!queue.isEmpty() && queue.peek().deliverAtMs <= targetMs) {
            Scheduled s = queue.poll();
            nowMs = s.deliverAtMs;
            Node to = nodes.get(s.msg.to);
            if (to != null && to.isAlive()) {
                to.handle(s.msg, this);
            }
        }
        nowMs = targetMs;
    }

    public long nowMs() { return nowMs; }

    public void log(String s) { System.out.println("[t=" + nowMs + "ms] " + s); }
}
