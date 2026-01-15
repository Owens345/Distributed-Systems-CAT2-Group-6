import java.util.concurrent.atomic.AtomicLong;

public final class LamportClock {
    private final AtomicLong t = new AtomicLong(0);

    public long tick() { return t.incrementAndGet(); }

    public long update(long incoming) {
        while (true) {
            long cur = t.get();
            long next = Math.max(cur, incoming) + 1;
            if (t.compareAndSet(cur, next)) return next;
        }
    }

    public long now() { return t.get(); }
}
