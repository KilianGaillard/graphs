package m1TSP2026;

import java.util.List;
import m1graphs2026.UndirectedGraph;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== 1. TEST INSTANCE DU COURS (8 VILLES EN DUR) ===");
        TSP lectureTSP = new TSP(
            new NodeInPlane(1, 1, 4),
            new NodeInPlane(2, 1, 2),
            new NodeInPlane(3, 0, 1),
            new NodeInPlane(4, 3, 4),
            new NodeInPlane(5, 4, 3),
            new NodeInPlane(6, 3, 2),
            new NodeInPlane(7, 5, 2),
            new NodeInPlane(8, 2, 0)
        );

        System.out.println(lectureTSP);
        System.out.println("Hometown : " + lectureTSP.getHometown().getId());


        UndirectedGraph mst = lectureTSP.primMinSpanTree();
        System.out.println("\n--- Arbre Couvrant Minimal (Prim) ---");
        System.out.println("Nombre de sommets : " + mst.nbNodes() + " | Nombre d'arêtes : " + mst.nbEdges());
        System.out.println(mst.toDotString());

        

        System.out.println("--- Test des méthodes de coût ---");
        List<NodeInPlane> basicCircuit = List.of(
            new NodeInPlane(1, 1, 4),
            new NodeInPlane(2, 1, 2),
            new NodeInPlane(3, 0, 1),
            new NodeInPlane(4, 3, 4),
            new NodeInPlane(5, 4, 3),
            new NodeInPlane(6, 3, 2),
            new NodeInPlane(7, 5, 2),
            new NodeInPlane(8, 2, 0)
        );
        System.out.printf("Coût réel : %.2f | Coût entier (carrés) : %d%n",
                TSP.costReal(basicCircuit), TSP.costInt(basicCircuit));

        /* =====================================================================
         * À DÉCOMMENTER DÈS QUE LES ALGORITHMES HAMILTONIENS SONT CODÉS :
         * =====================================================================
        System.out.println("\n--- Comparaison des stratégies sur l'instance du cours ---");
        printSolution("Aléatoire", lectureTSP.randomHamiltonianCircuit());
        printSolution("Arbre couvrant (Prim)", lectureTSP.spanTreeBasedHamiltonianCircuit());
        printSolution("Plus proche voisin", lectureTSP.nearestNeighbourHamiltonianCircuit());
        printSolution("Optimal (Brute-force)", lectureTSP.optimalHamiltonianCircuit());
        */

        System.out.println("\n=== 2. TEST INSTANCE ALÉATOIRE (10 VILLES) ===");
        TSP randomTSP = new TSP(10, 100);
        System.out.println(randomTSP);
        UndirectedGraph randomMst = randomTSP.primMinSpanTree();
        System.out.println("MST généré : " + randomMst.nbNodes() + " sommets, " + randomMst.nbEdges() + " arêtes.");

        System.out.println("\n=== 3. TEST LECTURE DE FICHIER (.gv / .tsp) ===");
        
        TSP fromFile = TSP.fromDotFile("pr76", ".tsp");
        if (fromFile != null) {
            System.out.println("Fichier chargé avec succès ! Hometown : " + fromFile.getHometown().getId());
            UndirectedGraph fileMst = fromFile.primMinSpanTree();
            System.out.println("MST pr76 : " + fileMst.nbNodes() + " sommets, " + fileMst.nbEdges() + " arêtes.");
        }
    }

    /**
     * Utilitary method for printing the cost of a hamiltonian circuit
     */
    private static void printSolution(String strategyName, List<NodeInPlane> circuit) {
        if (circuit == null || circuit.isEmpty()) {
            System.out.println(strategyName + " : aucune solution.");
            return;
        }
        StringBuilder path = new StringBuilder();
        for (NodeInPlane n : circuit) {
            path.append(n.getId()).append(" -> ");
        }
        path.append(circuit.get(0).getId());

        System.out.printf("%-25s | Coût réel: %8.2f | Coût int: %8d | Circuit: %s%n",
                strategyName, TSP.costReal(circuit), TSP.costInt(circuit), path);
    }
}