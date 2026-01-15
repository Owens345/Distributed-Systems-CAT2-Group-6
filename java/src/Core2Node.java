import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public final class Core2Node extends CoreNode {
    private final TransactionProtocol protocol = new TransactionProtocol(Set.of("Edge1","Edge2","Cloud1"));
    private final DeadlockDetector deadlock = new DeadlockDetector();
    private long versionCounter = 0;

    public Core2Node(Dataset.NodeMetrics metrics) { super(metrics); }

    @Override
    public void handle(Message msg, NetworkSimulator net) {
        if (!alive) return;
        onReceive(msg);

        switch (msg.type) {
            case RPC_REQUEST -> {
                // Translate RPC into a transaction on a single key (toy)
                String key = "k" + ThreadLocalRandom.current().nextInt(1,4);
                String value = "v" + ThreadLocalRandom.current().nextInt(1000);

                String txId = UUID.randomUUID().toString();
                long ver = ++versionCounter;
                var txn = new TransactionProtocol.Txn(txId, key, value, ver);
                protocol.startTxn(txn);

                // Prepare phase
                for (String p : protocol.participants()) {
                    var prepare = new Message(id(), p, Message.Type.TX_PREPARE, onSend(),
                            Map.of("txId", txId, "key", key, "value", value, "ver", ver));
                    net.send(prepare);
                }

                // Ask Core1 to validate a "certificate" path for Byzantine sensitivity (toy)
                var certify = new Message(id(), "Core1", Message.Type.TX_PREPARE, onSend(),
                        Map.of("txId", txId, "ver", ver, "key", key));
                net.send(certify);
            }
            case TX_VOTE -> {
                String txId = (String) msg.payload.get("txId");
                String from = msg.from;
                TransactionProtocol.Vote v = TransactionProtocol.Vote.valueOf((String) msg.payload.get("vote"));
                protocol.recordVote(txId, from, v);

                // Deadlock simulation signal
                if (ThreadLocalRandom.current().nextDouble() < 0.08) {
                    deadlock.observeWait("txA", "txB");
                    deadlock.observeWait("txB", "txC");
                    deadlock.observeWait("txC", "txA");
                    deadlock.findCycle().ifPresent(cycle -> {
                        deadlock.chooseVictim(cycle).ifPresent(victim -> {
                            net.log("DEADLOCK cycle=" + cycle + " victim=" + victim + " -> ABORT");
                            deadlock.clearTx(victim);
                        });
                    });
                }

                if (protocol.allYes(txId)) {
                    // Commit
                    var txn = protocol.txn(txId);
                    for (String p : protocol.participants()) {
                        var commit = new Message(id(), p, Message.Type.TX_COMMIT, onSend(),
                                Map.of("txId", txId, "key", txn.key, "value", txn.value, "ver", txn.version));
                        net.send(commit);
                    }
                    // Replicate durable log to cloud
                    var repl = new Message(id(), "Cloud1", Message.Type.REPLICATE, onSend(),
                            Map.of("key", txn.key, "value", txn.value, "ver", txn.version));
                    net.send(repl);

                    // Notify original edge (simulate response routing)
                    var resp = new Message(id(), msg.payload.getOrDefault("replyTo","Edge1").toString(),
                            Message.Type.RPC_RESPONSE, onSend(),
                            Map.of("txId", txId, "status", "COMMITTED", "key", txn.key, "ver", txn.version));
                    net.send(resp);
                }
            }
            default -> net.log(id() + " ignored " + msg.type);
        }
    }

    public DeadlockDetector deadlock() { return deadlock; }
}
