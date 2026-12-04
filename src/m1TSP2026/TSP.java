package m1TSP2026;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;
import m1graphs2026.Edge;
import m1graphs2026.Node;
import m1graphs2026.UndirectedGraph;


public class TSP {

    private static final int DEFAULT_SIZE = 10;
    private static final int DEFAULT_SQUARE_SIZE = 100;

    
    private final Set<NodeInPlane> nodes;

    public TSP(NodeInPlane... nodes){
        this.nodes = new HashSet();
        if(nodes!= null) {
            Collections.addAll(this.nodes, nodes);
        }
    }

    public TSP(int size, int squareSize) {
        if(size < 0 || squareSize <=0){
            throw new IllegalArgumentException("Invalid size (must be postive) or squareSize (must be strictly positive");
        }

        if(size > squareSize * squareSize){
            throw new IllegalArgumentException("Not enough distinct coordinates to create all of the nodes");
        }

        this.nodes = new HashSet<>();
        int id = 1;
        while(this.nodes.size() < size) {
            NodeInPlane to_add = new NodeInPlane(id,squareSize);
            if(this.nodes.add(to_add)){
                id++;
            }
        }
    }

    public TSP(int size){
        this(size, DEFAULT_SQUARE_SIZE);
    }

    public TSP(){
        this(DEFAULT_SIZE, DEFAULT_SQUARE_SIZE);
    }

    @Override
    public String toString(){
        StringBuilder sb = new StringBuilder();
        sb.append("graph {\n");

        List<NodeInPlane> sortedNodes = new ArrayList<>(this.nodes);
        Collections.sort(sortedNodes);

        for(NodeInPlane n : sortedNodes) {
            sb.append(" ").append(n.getId()).append(" [pos=\"").append(n.getPosition().getX()).append(",").append(n.getPosition().getY()).append("!\"]\n");
        }

        sb.append("}\n");

        return sb.toString();
    }


    public NodeInPlane getHometown(){

        if (this.nodes.isEmpty()) {
            return null;
        }
        for (NodeInPlane n : this.nodes) {
            if (n.getId() == 1) {
                return n;
            }
        }

        List<NodeInPlane> sortedNodes = new ArrayList<>(this.nodes);
        Collections.sort(sortedNodes);
        return sortedNodes.get(0);
    }

    public UndirectedGraph primMinSpanTree() {
        Map<NodeInPlane,NodeInPlane> father = new HashMap<>();
        UndirectedGraph result = new UndirectedGraph();


        NodeInPlane root = getHometown();

        Map<NodeInPlane,NodePrioQ> entries = new HashMap<>();
        PriorityQueue<NodePrioQ> Q = new PriorityQueue<>();

        for(NodeInPlane n : nodes){
            father.put(n,null);
            int p = n.equals(root) ? 0 : Integer.MAX_VALUE;
            NodePrioQ entry = new NodePrioQ(n, p);
            entries.put(n, entry);
            Q.add(entry);
        }
        

        while(!Q.isEmpty()) {
            NodeInPlane u = (NodeInPlane) Q.poll().getNode();
            for(NodeInPlane neighbor : this.nodes) {
                if(Q.contains(entries.get(neighbor))&& u.distanceIntSqWith(neighbor) < entries.get(neighbor).getPriority()) {
                    father.put(neighbor,u);
                    Q.remove(entries.get(neighbor));
                    entries.get(neighbor).setPriority(u.distanceIntSqWith(neighbor));
                    Q.add(entries.get(neighbor));
                }
            }
        }
        for(Map.Entry<NodeInPlane,NodeInPlane> entry : father.entrySet()) {
            result.addNode((Node) entry.getKey());
            if(entry.getValue()!=null){
                result.addEdge(new Edge(entry.getKey(),entry.getValue(), (Integer) entry.getKey().distanceIntSqWith(entry.getValue())));
            }
            
        }

        return result;
     }


    public static Double costReal(List<NodeInPlane> hamCirc) {
        double result = 0.0;
        if(hamCirc == null || hamCirc.size()<2) {
            return 0.0;
        }
        else {
            
            for(int i = 0; i< hamCirc.size(); i++) {
                NodeInPlane u = hamCirc.get(i);
                NodeInPlane v = hamCirc.get(i+1);
                result = result + u.distanceWith(v);
            }
        }
        return result;
    }

    public static Integer costInt(List<NodeInPlane> hamCirc) {
        int result = 0;
        if(hamCirc == null || hamCirc.size()<2) {
            return 0;
        }
        else {
            
            for(int i = 0; i< hamCirc.size(); i++) {
                NodeInPlane u = hamCirc.get(i);
                NodeInPlane v = hamCirc.get(i+1);
                result = result + u.distanceIntSqWith(v);
            }
        }
        return result;
    }
}
