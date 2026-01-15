import java.util.Map;

public final class CloudNode extends Node {
    public CloudNode(Dataset.NodeMetrics metrics) { super(metrics); }

    @Override
    public void handle(Message msg, NetworkSimulator net) {
        if (!alive) return;
        onReceive(msg);

        switch (msg.type) {
            case REPLICATE -> {
                // Durable log replica (toy): accept and store.
                String key = (String) msg.payload.get("key");
                String value = (String) msg.payload.get("value");
                long ver = (long) msg.payload.get("ver");
                applyWrite(key, value, ver);
                net.log(id() + " durably replicated key=" + key + " ver=" + ver);
            }
            case RPC_REQUEST -> {
                // Analytics path (read-heavy) - respond with a simple computed metric
                String key = (String) msg.payload.getOrDefault("key", "k");
                int size = read(key).map(String::length).orElse(0);
                var resp = new Message(id(), msg.from, Message.Type.RPC_RESPONSE, onSend(),
                        Map.of("analytics_len", size, "key", key));
                net.send(resp);
            }
            default -> net.log(id() + " ignored " + msg.type);
        }
    }
}
