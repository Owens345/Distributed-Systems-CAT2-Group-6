import java.util.*;

public final class Dataset {
    public static final class NodeMetrics {
        public final String node;
        public final String layer;
        public final int latencyMs;
        public final int throughputMbps;
        public final double packetLossPct;
        public final int cpuPct;
        public final double memoryGb;
        public final int txPerSec;
        public final int locksPct;
        public final FailureType failureType;
        public final List<String> services;

        public NodeMetrics(String node, String layer, int latencyMs, int throughputMbps, double packetLossPct,
                           int cpuPct, double memoryGb, int txPerSec, int locksPct,
                           FailureType failureType, List<String> services) {
            this.node = node;
            this.layer = layer;
            this.latencyMs = latencyMs;
            this.throughputMbps = throughputMbps;
            this.packetLossPct = packetLossPct;
            this.cpuPct = cpuPct;
            this.memoryGb = memoryGb;
            this.txPerSec = txPerSec;
            this.locksPct = locksPct;
            this.failureType = failureType;
            this.services = services;
        }
    }

    public enum FailureType { CRASH, OMISSION, BYZANTINE }

    public static List<NodeMetrics> loadStatic() {
        return List.of(
                new NodeMetrics("Edge1", "Edge", 12, 500, 0.2, 45, 4.0, 120, 5, FailureType.CRASH,
                        List.of("RPC", "REPLICATION", "EVENT_ORDERING")),
                new NodeMetrics("Edge2", "Edge", 15, 470, 0.5, 50, 4.5, 100, 8, FailureType.OMISSION,
                        List.of("RPC", "MIGRATION", "FAILURE_RECOVERY")),
                new NodeMetrics("Core1", "Core", 8, 1000, 0.1, 65, 8.0, 250, 12, FailureType.BYZANTINE,
                        List.of("TX_COMMIT", "2PC_3PC")),
                new NodeMetrics("Core2", "Core", 10, 950, 0.2, 58, 7.5, 230, 10, FailureType.CRASH,
                        List.of("RECOVERY", "LOAD_BALANCE", "DEADLOCK_DETECT")),
                new NodeMetrics("Cloud1", "Cloud", 22, 1250, 0.4, 72, 16.0, 300, 15, FailureType.OMISSION,
                        List.of("ANALYTICS", "RPC", "DSM"))
        );
    }

    private Dataset() {}
}
