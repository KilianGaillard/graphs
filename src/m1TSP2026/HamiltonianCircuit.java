package m1TSP2026;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;


public class HamiltonianCircuit extends ArrayList<NodeInPlane> {

    public HamiltonianCircuit() {
        super();
    }

    public HamiltonianCircuit(Collection<? extends NodeInPlane> nodes) {
        super(nodes);
    }

   
    public double costReal() {
        if (this.size() < 2) {
            return 0.0;
        }
        double total = 0.0;
        int n = this.size();
        for (int i = 0; i < n; i++) {
            NodeInPlane u = this.get(i);
            NodeInPlane v = this.get((i + 1) % n);
            total += u.distanceWith(v);
        }
        return total;
    }

    
    public int costInt() {
        if (this.size() < 2) {
            return 0;
        }
        int total = 0;
        int n = this.size();
        for (int i = 0; i < n; i++) {
            NodeInPlane u = this.get(i);
            NodeInPlane v = this.get((i + 1) % n);
            total += u.distanceIntSqWith(v);
        }
        return total;
    }

    @Override
    public String toString() {
        if (this.isEmpty()) {
            return "Empty circuit";
        }
        StringBuilder sb = new StringBuilder();
        for (NodeInPlane node : this) {
            sb.append(node.getId()).append(" -> ");
        }
        sb.append(this.get(0).getId());
        return sb.toString();
    }

    public List<NodeInPlane> randomHamiltonianCircuit() {
        int nBornes = ThreadLocalRandom.current().nextInt(1, this.size());
    }
}