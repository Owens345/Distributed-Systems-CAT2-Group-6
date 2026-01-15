import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * (l) Hybrid commit protocol:
 * - Fast path: 3PC-like prepare/vote/commit with Core2 coordinating.
 * - Byzantine guard: Core1 signs/validates "commit certificates" using quorum logic (toy).
 *
 * This is a simplified teaching implementation.
 */
public final class TransactionProtocol {
    public enum Vote { YES, NO }

    public static final class Txn {
        public final String txId;
        public final String key;
        public final String value;
        public final long version;

        public Txn(String txId, String key, String value, long version) {
            this.txId = txId;
            this.key = key;
            this.value = value;
            this.version = version;
        }
    }

    private final Set<String> participants; // e.g., Edge1, Edge2, Cloud1
    private final Map<String, Map<String, Vote>> votes = new ConcurrentHashMap<>();
    private final Map<String, Txn> txns = new ConcurrentHashMap<>();

    public TransactionProtocol(Set<String> participants) {
        this.participants = participants;
    }

    public void startTxn(Txn txn) {
        txns.put(txn.txId, txn);
        votes.put(txn.txId, new ConcurrentHashMap<>());
    }

    public void recordVote(String txId, String from, Vote v) {
        votes.computeIfAbsent(txId, _ -> new ConcurrentHashMap<>()).put(from, v);
    }

    public boolean allYes(String txId) {
        Map<String, Vote> vs = votes.getOrDefault(txId, Map.of());
        for (String p : participants) {
            if (vs.get(p) != Vote.YES) return false;
        }
        return true;
    }

    public Txn txn(String txId) { return txns.get(txId); }

    public Set<String> participants() { return participants; }
}
