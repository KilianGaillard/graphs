package m1TSP2026;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Scanner;
import java.util.Set;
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

    public static TSP fromDotFile(String filename) {
        return fromDotFile(filename, ".gv");
    }

    public static TSP fromDotFile(String filename, String extension) {
        String ext = extension.startsWith(".") ? extension : "." + extension;
        File file = new File(filename + ext);
        List<NodeInPlane> nodeList = new ArrayList<>();

        try (Scanner fileScanner = new Scanner(file)) {
            while (fileScanner.hasNextLine()) {
                String line = fileScanner.nextLine().trim();

                if (line.isEmpty() || !Character.isDigit(line.charAt(0))) {
                    continue;
                }

                String[] tokens = line.replaceAll("[^0-9]+", " ").trim().split("\\s+");

                if (tokens.length >= 3) {
                    int id = Integer.parseInt(tokens[0]);
                    int x = Integer.parseInt(tokens[1]);
                    int y = Integer.parseInt(tokens[2]);
                    nodeList.add(new NodeInPlane(id, x, y));
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Fichier introuvable : " + file.getPath());
            return null;
        }

        return new TSP(nodeList.toArray(new NodeInPlane[0]));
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
                result.addEdge(entry.getKey(), entry.getValue(), entry.getKey().distanceIntSqWith(entry.getValue()));
            }
            
        }

        return result;
     }


    public static Double costReal(List<NodeInPlane> hamCirc) {
        return (hamCirc == null) ? 0.0 : new HamiltonianCircuit(hamCirc).costReal();
    }

    public static Integer costInt(List<NodeInPlane> hamCirc) {
        return (hamCirc == null) ? 0 : new HamiltonianCircuit(hamCirc).costInt();
    }



    public List<NodeInPlane> randomHamiltonianCircuit() {
        List<NodeInPlane> result = new ArrayList<>();
        if (this.nodes.isEmpty()) {
            return result;
        }

        NodeInPlane hometown = getHometown();
        result.add(hometown);
        
        List<NodeInPlane> remaining = new ArrayList<>();
        for (NodeInPlane n : this.nodes) {
            if (!n.equals(hometown)) {
                remaining.add(n);
            }
        }

        Collections.shuffle(remaining);
        result.addAll(remaining);

        return result;
    }
}
