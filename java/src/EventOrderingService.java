import java.util.Comparator;
import java.util.PriorityQueue;

public final class EventOrderingService {
    // Orders by Lamport timestamp, then by message id (stable tie-break)
    private final PriorityQueue<Message> pq = new PriorityQueue<>(
            Comparator.<Message>comparingLong(m -> m.lamportTs).thenComparing(m -> m.id)
    );

    public void observe(Message msg) {
        if (msg.type == Message.Type.RPC_REQUEST || msg.type == Message.Type.EVENT) {
            pq.add(msg);
        }
    }

    public Message pollNext() { return pq.poll(); }

    public int backlog() { return pq.size(); }
}
