import java.util.*;

/**
 * (m) Distributed deadlock detection/resolution (toy):
 * - Wait-for graph maintained at Core2.
 * - Cycle detection via DFS.
 * - Resolution: abort youngest transaction in cycle.
 */
public final class DeadlockDetector {
    private final Map<String, Set<String>> waitFor = new HashMap<>();
    private final Map<String, Long> txStartTime = new HashMap<>();

    public void observeWait(String tx, String waitsOn) {
        waitFor.computeIfAbsent(tx, _ -> new HashSet<>()).add(waitsOn);
        txStartTime.putIfAbsent(tx, System.nanoTime());
    }

    public Optional<List<String>> findCycle() {
        Set<String> visited = new HashSet<>();
        Set<String> stack = new HashSet<>();
        Deque<String> path = new ArrayDeque<>();

        for (String n : waitFor.keySet()) {
            if (dfs(n, visited, stack, path)) {
                return Optional.of(new ArrayList<>(path));
            }
        }
        return Optional.empty();
    }

    private boolean dfs(String n, Set<String> visited, Set<String> stack, Deque<String> path) {
        if (stack.contains(n)) {
            path.addFirst(n);
            return true;
        }
        if (visited.contains(n)) return false;

        visited.add(n);
        stack.add(n);

        for (String m : waitFor.getOrDefault(n, Set.of())) {
            if (dfs(m, visited, stack, path)) {
                path.addFirst(n);
                return true;
            }
        }
        stack.remove(n);
        return false;
    }

    public Optional<String> chooseVictim(List<String> cycle) {
        // Abort "youngest" (largest start time)
        return cycle.stream()
                .max(Comparator.comparingLong(tx -> txStartTime.getOrDefault(tx, 0L)));
    }

    public void clearTx(String tx) {
        waitFor.remove(tx);
        for (Set<String> deps : waitFor.values()) deps.remove(tx);
        txStartTime.remove(tx);
    }
}
