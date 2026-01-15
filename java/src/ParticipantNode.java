import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Generic participant for prepare/vote/commit.
 * Omission and crash modeled by NetworkSimulator packet loss and Node.alive.
 */
public final class ParticipantNode extends Node {
    public ParticipantNode(Dataset.NodeMetrics metrics) { super(metrics); }

    @Override
    public void handle(Message msg, NetworkSimulator net) {
        if (!alive) return;
        onReceive(msg);

        switch (msg.type) {
            case TX_PREPARE -> {
                // Vote decision based on simulated lock contention and resource pressure.
                double lockPenalty = m.locksPct / 100.0;
                double cpuPenalty = m.cpuPct / 100.0;
                double pYes = 1.0 - (0.35 * lockPenalty + 0.25 * cpuPenalty);

                boolean yes = ThreadLocalRandom.current().nextDouble() < pYes;
                var vote = new Message(id(), msg.from, Message.Type.TX_VOTE, onSend(),
                        Map.of("txId", msg.payload.get("txId"), "vote", yes ? "YES" : "NO"));
                net.send(vote);
            }
            case TX_COMMIT -> {
                String key = (String) msg.payload.get("key");
                String value = (String) msg.payload.get("value");
                long ver = (long) msg.payload.get("ver");
                applyWrite(key, value, ver);
                // replicate to edges if this node is Cloud1 or Core2 (toy hook handled elsewhere)
            }
            default -> {}
        }
    }
}
