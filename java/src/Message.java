import java.util.Map;
import java.util.UUID;

public final class Message {
    public enum Type { RPC_REQUEST, RPC_RESPONSE, TX_PREPARE, TX_VOTE, TX_COMMIT, TX_ABORT, HEARTBEAT, MIGRATE, REPLICATE, EVENT }

    public final String id;
    public final String from;
    public final String to;
    public final Type type;
    public final long lamportTs;
    public final Map<String, Object> payload;

    public Message(String from, String to, Type type, long lamportTs, Map<String, Object> payload) {
        this.id = UUID.randomUUID().toString();
        this.from = from;
        this.to = to;
        this.type = type;
        this.lamportTs = lamportTs;
        this.payload = payload;
    }
}
