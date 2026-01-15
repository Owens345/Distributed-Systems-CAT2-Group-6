import java.util.Map;

public final class EdgeNode extends Node {
    private final EventOrderingService ordering = new EventOrderingService();

    public EdgeNode(Dataset.NodeMetrics metrics) { super(metrics); }

    @Override
    public void handle(Message msg, NetworkSimulator net) {
        if (!alive) return;
        onReceive(msg);

        switch (msg.type) {
            case RPC_REQUEST -> {
                // Order events locally, then forward to Core2 for fast path commit.
                ordering.observe(msg);
                var forwarded = new Message(id(), "Core2", Message.Type.RPC_REQUEST, onSend(),
                        Map.of("rpc", msg.payload, "orderedTs", msg.lamportTs));
                net.send(forwarded);
            }
            case RPC_RESPONSE -> {
                // In a real system we'd reply to client. Here we just log.
                net.log(id() + " received RPC_RESPONSE " + msg.payload);
            }
            case REPLICATE -> {
                // Apply replicated state.
                String key = (String) msg.payload.get("key");
                String value = (String) msg.payload.get("value");
                long ver = (long) msg.payload.get("ver");
                applyWrite(key, value, ver);
            }
            default -> net.log(id() + " ignored " + msg.type);
        }
    }

    public EventOrderingService ordering() { return ordering; }
}
