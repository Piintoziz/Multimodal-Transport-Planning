package pt.pa.utils;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.GraphEdgeList;
import com.brunomnsilva.smartgraph.graph.Vertex;
import pt.pa.model.Route;
import pt.pa.model.Stop;
import pt.pa.view.TransportMap;

import java.util.*;

public class PathCalculator {

    /**
     * Classe para encapsular o resultado do caminho encontrado.
     */
    public static class PathResult {
        private List<Stop> path;
        private List<String> transports;
        private double totalCost;

        public PathResult(List<Stop> path, double totalCost, List<String> transports) {
            this.path = path;
            this.totalCost = totalCost;
            this.transports = transports;
        }

        public List<Stop> getPath() {
            return path;
        }

        public double getTotalCost() {
            return totalCost;
        }

        public List<String> getTransports(){ return transports; }
    }

    private final GraphEdgeList<Stop, Route> graph;
    private final TransportMap transportMap; // Referência ao TransportMap

    public PathCalculator(TransportMap transportMap) {
        this.transportMap = transportMap;
        this.graph = transportMap.getGraph();
    }

    /**
     * Encontra o caminho de menor custo entre a origem e o destino com base no critério e nos meios de transporte selecionados.
     *
     * @param origin         Paragem de origem
     * @param destination    Paragem de destino
     * @param criterio      Critério de otimização ("distância", "duração", "sustentabilidade")
     * @param transportModes Lista de meios de transporte selecionados
     * @return Resultado contem o o caminho e o custo total
     */

    public PathResult findPath(Stop origin, Stop destination, String criterio, List<String> transportModes) {
        // Obter os vértices correspondentes
        Vertex<Stop> originVertex = transportMap.getVertexByStop(origin);
        Vertex<Stop> destinationVertex = transportMap.getVertexByStop(destination);

        if (originVertex == null || destinationVertex == null) {
            throw new IllegalArgumentException("A origem ou o destino não existe no grafo.");
        }

        // Definir o critério de custo
        CostFunction costFunction = getCostFunction(criterio, transportModes);

        // Heurística baseada na distância Euclidiana
        HeuristicFunction heuristic = new HeuristicFunction(destination);

        // Estruturas do A*
        PriorityQueue<Node> openSet = new PriorityQueue<>(Comparator.comparingDouble(n -> n.fScore));
        Map<Vertex<Stop>, Vertex<Stop>> cameFrom = new HashMap<>();
        Map<Vertex<Stop>, Double> gScore = new HashMap<>();

        gScore.put(originVertex, 0.0);
        openSet.add(new Node(originVertex, heuristic.estimate(originVertex.element())));

        while (!openSet.isEmpty()) {
            Node currentNode = openSet.poll();
            Vertex<Stop> current = currentNode.vertex;

            if (current.equals(destinationVertex)) {
                return reconstructPath(cameFrom, current, gScore.get(current));
            }

            for (Edge<Route, Stop> edge : graph.incidentEdges(current)) {
                Vertex<Stop> neighborVertex = getNeighbor(current, edge);
                if (neighborVertex == null) continue;

                // Calcular o custo para cada meio de transporte selecionado e escolher o mínimo
                double tentativeGScore = Double.MAX_VALUE;

                for (String mode : transportModes) {
                    double cost = costFunction.calculate(edge.element(), mode);
                    if (cost < tentativeGScore && cost >= 0) { // Ignorar modos com custo inválido
                        tentativeGScore = cost;
                    }
                }

                if (tentativeGScore == Double.MAX_VALUE) {
                    continue; // Nenhum meio de transporte válido para esta aresta
                }

                double totalGScore = gScore.get(current) + tentativeGScore;

                if (totalGScore < gScore.getOrDefault(neighborVertex, Double.MAX_VALUE)) {
                    cameFrom.put(neighborVertex, current);
                    gScore.put(neighborVertex, totalGScore);
                    double fScore = totalGScore + heuristic.estimate(neighborVertex.element());
                    openSet.add(new Node(neighborVertex, fScore));
                }
            }
        }

        return null;
    }





     //* Reconstrói o caminho encontrado pelo A*.

    private PathResult reconstructPath(Map<Vertex<Stop>, Vertex<Stop>> cameFrom, Vertex<Stop> current, double totalCost) {
        List<Stop> path = new LinkedList<>();
        List<String> transportModes = new LinkedList<>(); // To store transport modes in order

        path.add(current.element());
        while (cameFrom.containsKey(current)) {
            Vertex<Stop> previous = cameFrom.get(current);

            // Identify the edge between `current` and `previous`
            Edge<Route, Stop> edge = findEdgeBetweenVertices(previous, current);
            if (edge != null) {
                // Find the transport mode with the lowest cost
                String transportMode = findLowestCostTransportMode(edge.element());
                transportModes.add(0, transportMode); // Insert at the start to maintain order
            }

            current = previous;
            path.add(0, current.element());
        }

        return new PathResult(path, totalCost, transportModes);
    }


    /**
     * Obtém a paragem vizinha a partir de uma aresta.
     */
    private Vertex<Stop> getNeighbor(Vertex<Stop> current, Edge<Route, Stop> edge) {
        Vertex<Stop>[] vertices = edge.vertices();
        Vertex<Stop> vertex1 = vertices[0];
        Vertex<Stop> vertex2 = vertices[1];

        if (vertex1.equals(current)) {
            return vertex2;
        } else if (vertex2.equals(current)) {
            return vertex1;
        }
        return null;
    }

    /**
     * Define a função de custo com base no critério e nos meios de transporte selecionados.
     */
    public CostFunction getCostFunction(String criterio, Collection<String> transportModes) {
        switch (criterio.toLowerCase()) {
            case "distância":
                return (route, mode) -> PathCalculator.calculateCost(route, "distância", mode);
            case "duração":
                return (route, mode) -> PathCalculator.calculateCost(route, "duração", mode);
            case "sustentabilidade":
                return (route, mode) -> PathCalculator.calculateCost(route, "sustentabilidade", mode);
            default:
                throw new IllegalArgumentException("Critério desconhecido: " + criterio);
        }
    }

    /**
     * Interface funcional para a função de custo.
     */
    @FunctionalInterface
    public interface CostFunction {
        double calculate(Route route, String transportMode);
    }

    /**
     * Função de heurística baseada na distância Euclidiana.
     */
    private class HeuristicFunction {
        private final Stop destination;

        public HeuristicFunction(Stop destination) {
            this.destination = destination;
        }

        public double estimate(Stop current) {
            double dx = current.getLatitude() - destination.getLatitude();
            double dy = current.getLongitude() - destination.getLongitude();
            return Math.sqrt(dx * dx + dy * dy);
        }
    }

    /**
     * Nó para a fila de prioridade do A*.
     */
    private class Node {
        Vertex<Stop> vertex;
        double fScore;

        public Node(Vertex<Stop> vertex, double fScore) {
            this.vertex = vertex;
            this.fScore = fScore;
        }
    }

    /**
     * Método existente para calcular o custo baseado no critério e meio de transporte.
     */
    public static double calculateCost(Route route, String criterio, String transportMode) {
        if (route == null) {
            throw new IllegalArgumentException("A rota não pode ser nula");
        }
        switch (criterio.toLowerCase()) {
            case "distância":
                return getDistance(route, transportMode);
            case "duração":
                return getDuration(route, transportMode);
            case "sustentabilidade":
                return getSustainability(route, transportMode);
            default:
                throw new IllegalArgumentException("Critério desconhecido: " + criterio);
        }
    }

    private static double getDistance(Route route, String transportMode) {
        switch (transportMode.toLowerCase()) {
            case "comboio":
                return route.getDistanceTrain() != null ? route.getDistanceTrain() : Double.MAX_VALUE;
            case "autocarro":
                return route.getDistanceBus() != null ? route.getDistanceBus() : Double.MAX_VALUE;
            case "barco":
                return route.getDistanceBoat() != null ? route.getDistanceBoat() : Double.MAX_VALUE;
            case "caminhada":
                return route.getDistanceWalk() != null ? route.getDistanceWalk() : Double.MAX_VALUE;
            case "bicicleta":
                return route.getDistanceBicycle() != null ? route.getDistanceBicycle() : Double.MAX_VALUE;
            default:
                throw new IllegalArgumentException("Meio de transporte desconhecido: " + transportMode);
        }
    }

    private static double getDuration(Route route, String transportMode) {
        switch (transportMode.toLowerCase()) {
            case "comboio":
                return route.getDurationTrain() != null ? route.getDurationTrain() : Double.MAX_VALUE;
            case "autocarro":
                return route.getDurationBus() != null ? route.getDurationBus() : Double.MAX_VALUE;
            case "barco":
                return route.getDurationBoat() != null ? route.getDurationBoat() : Double.MAX_VALUE;
            case "caminhada":
                return route.getDurationWalk() != null ? route.getDurationWalk() : Double.MAX_VALUE;
            case "bicicleta":
                return route.getDurationBicycle() != null ? route.getDurationBicycle() : Double.MAX_VALUE;
            default:
                throw new IllegalArgumentException("Meio de transporte desconhecido: " + transportMode);
        }
    }

    private static double getSustainability(Route route, String transportMode) {
        // Assumindo que a sustentabilidade está relacionada ao custo financeiro
        switch (transportMode.toLowerCase()) {
            case "comboio":
                return route.getCostTrain() != null ? route.getCostTrain() : Double.MAX_VALUE;
            case "autocarro":
                return route.getCostBus() != null ? route.getCostBus() : Double.MAX_VALUE;
            case "barco":
                return route.getCostBoat() != null ? route.getCostBoat() : Double.MAX_VALUE;
            case "caminhada":
                return route.getCostWalk() != null ? route.getCostWalk() : Double.MAX_VALUE;
            case "bicicleta":
                return route.getCostBicycle() != null ? route.getCostBicycle() : Double.MAX_VALUE;
            default:
                throw new IllegalArgumentException("Meio de transporte desconhecido: " + transportMode);
        }
    }

    private Edge<Route, Stop> findEdgeBetweenVertices(Vertex<Stop> source, Vertex<Stop> destination) {
        for (Edge<Route, Stop> edge : graph.incidentEdges(source)) {
            Vertex<Stop> neighbor = getNeighbor(source, edge);
            if (neighbor != null && neighbor.equals(destination)) {
                return edge;
            }
        }
        return null;
    }

    private String findLowestCostTransportMode(Route route) {
        List<String> transportModes = Arrays.asList("comboio", "autocarro", "barco", "caminhada", "bicicleta");
        String bestMode = null;
        double lowestCost = Double.MAX_VALUE;

        for (String mode : transportModes) {
            double cost = PathCalculator.calculateCost(route, "distância", mode); // Use the appropriate criterion
            if (cost < lowestCost && cost >= 0) { // Ignore invalid costs
                lowestCost = cost;
                bestMode = mode;
            }
        }

        return bestMode;
    }


    public PathCalculator.PathResult customPath(List<Stop> selectedStops, String criterio, List<String> transportModes) {
        if (selectedStops == null || selectedStops.size() < 2) {
            throw new IllegalArgumentException("At least two stops must be selected to calculate a path.");
        }

        // Get the first and last stops from the list
        Stop origin = selectedStops.get(0);
        Stop destination = selectedStops.get(selectedStops.size() - 1);

        return findPath(origin, destination, criterio, transportModes);
    }
}
