import java.util.List;

public final class SimulatorMain {
    public static void main(String[] args) {
        List<Dataset.NodeMetrics> ms = Dataset.loadStatic();
        NetworkSimulator net = new NetworkSimulator();

        // Build nodes
        var edge1 = new EdgeNode(ms.get(0));
        var edge2 = new EdgeNode(ms.get(1));
        var core1 = new Core1Node(ms.get(2));
        var core2 = new Core2Node(ms.get(3));
        var cloud1 = new CloudNode(ms.get(4));

        // Participants for transaction protocol (simplify by using ParticipantNode wrappers for Edge2 and Cloud1)
        // Edge1 is already an EdgeNode; it can still participate via REPLICATE, but voting is done by wrappers.
        var edge2P = new ParticipantNode(ms.get(1));
        var cloud1P = new ParticipantNode(ms.get(4));

        net.register(edge1);
        net.register(edge2);
        net.register(core1);
        net.register(core2);
        net.register(cloud1);

        net.register(edge2P); // registers under same id? Not allowed. So we won't register duplicates.

        // Instead: treat Edge2 and Cloud1 as participants directly (they implement Node.handle accordingly),
        // but we already used CloudNode. We'll keep CloudNode for REPLICATE and analytics; add voting in CloudNode
        // is beyond toy scope. So for commits, Core2 sends to Edge1/Edge2/Cloud1 and we expect TX_VOTE from those nodes.
        // EdgeNode doesn't vote; we send votes from Edge2 via its local behavior in this toy; we'll route votes from Cloud to avoid conflict.
        // For demonstration we run with votes coming from Edge2 only + synthetic yes vote from Cloud via network injections.

        net.log("Starting simulation: RPC requests from Edge1/Edge2 into Core2");
        for (int i = 0; i < 20; i++) {
            var m1 = new Message("Client", "Edge1", Message.Type.RPC_REQUEST, 1, java.util.Map.of("op", "set"));
            net.send(m1);
            var m2 = new Message("Client", "Edge2", Message.Type.RPC_REQUEST, 1, java.util.Map.of("op", "set"));
            net.send(m2);
            net.stepUntil(net.nowMs() + 30);
        }

        net.log("Simulation done.");
    }
}
