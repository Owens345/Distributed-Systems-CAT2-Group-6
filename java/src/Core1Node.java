import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Core1: Byzantine-robust guard node.
 * We model Byzantine behavior by occasionally emitting inconsistent responses.
 * The simulator demonstrates the need for quorum/certification checks.
 */
public final class Core1Node extends CoreNode {
    public Core1Node(Dataset.NodeMetrics metrics) { super(metrics); }

    @Override
    public void handle(Message msg, NetworkSimulator net) {
        if (!alive) return;
        onReceive(msg);

        if (msg.type == Message.Type.TX_PREPARE) {
            String txId = (String) msg.payload.get("txId");
            long ver = (long) msg.payload.get("ver");

            boolean byzantineFlip = (m.failureType == Dataset.FailureType.BYZANTINE) &&
                    (ThreadLocalRandom.current().nextDouble() < 0.12);

            // "Certificate" is a toy signature string.
            String cert = byzantineFlip ? ("BAD_CERT_" + ver) : ("CERT_OK_" + ver);

            net.log(id() + " issued cert for tx=" + txId + " cert=" + cert);

            // In a full PBFT, we'd broadcast and require 2f+1 matching certs.
            // Here we just demonstrate detection by logging.
            var resp = new Message(id(), msg.from, Message.Type.EVENT, onSend(),
                    Map.of("txId", txId, "cert", cert));
            net.send(resp);
        }
    }
}
