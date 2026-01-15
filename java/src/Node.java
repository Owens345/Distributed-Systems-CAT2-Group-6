import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public abstract class Node {
    protected final Dataset.NodeMetrics m;
    protected final LamportClock clock = new LamportClock();

    // Simulated state
    protected volatile boolean alive = true;
    protected final Map<String, String> kv = new ConcurrentHashMap<>();
    protected final Map<String, Long> versions = new ConcurrentHashMap<>();

    public Node(Dataset.NodeMetrics metrics) { this.m = metrics; }

    public String id() { return m.node; }
    public Dataset.NodeMetrics metrics() { return m; }

    public boolean isAlive() { return alive; }
    public void crash() { alive = false; }
    public void recover() { alive = true; }

    public long onReceive(Message msg) { return clock.update(msg.lamportTs); }
    public long onSend() { return clock.tick(); }

    public abstract void handle(Message msg, NetworkSimulator net);

    // Strongly-consistent write via commit protocol will call applyWrite()
    public void applyWrite(String key, String value, long version) {
        kv.put(key, value);
        versions.put(key, version);
    }

    public Optional<String> read(String key) { return Optional.ofNullable(kv.get(key)); }
    public long readVersion(String key) { return versions.getOrDefault(key, 0L); }
}
