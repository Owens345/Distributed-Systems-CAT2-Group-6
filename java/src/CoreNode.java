public sealed abstract class CoreNode extends Node permits Core1Node, Core2Node {
    public CoreNode(Dataset.NodeMetrics metrics) { super(metrics); }
}
