package m1TSP2026;

public class NodePrioQ implements Comparable<NodePrioQ>{
    private NodeInPlane node;
    private int priority;

    public NodePrioQ(NodeInPlane node, int priority) {
        this.node = node;
        this.priority = priority;
    }

    public NodeInPlane getNode() {return node;}

    public int getPriority() {return priority;}

    public void setPriority(int prio){this.priority = prio;}

    @Override
    public int compareTo(NodePrioQ other) {
        return Integer.compare(this.priority, other.priority);
    }
}
