package pt.pa.view;

import com.brunomnsilva.smartgraph.graph.Edge;
import com.brunomnsilva.smartgraph.graph.GraphEdgeList;
import com.brunomnsilva.smartgraph.graph.Vertex;
import pt.pa.model.Route;
import pt.pa.model.Stop;

import java.util.*;

import com.brunomnsilva.smartgraph.graph.GraphEdgeList;
import pt.pa.utils.Logger;
import pt.pa.utils.PathCalculator;

public class TransportMap {

        private final GraphEdgeList<Stop, Route> graph;
        private final Map<String, Stop> stopsMap;

        private final Map<Route, Edge<Route, Stop>> routeEdgeMap;

        private final Map<Stop, Vertex<Stop>> stopVertexMap; // Novo mapeamento




    public TransportMap() {
            this.graph = new GraphEdgeList<>();
            this.stopsMap = new HashMap<>();
            this.routeEdgeMap = new HashMap<>();
            this.stopVertexMap = new HashMap<>();
        }

    public void addStop(Stop stop) {
        if (!stopsMap.containsKey(stop.getCode())) {
            stopsMap.put(stop.getCode(), stop);
            Vertex<Stop> vertex = graph.insertVertex(stop);
            stopVertexMap.put(stop, vertex); // Adiciona ao mapeamento
            Logger.getInstance().info("Paragem adicionada: " + stop.getCode()); //Logger
        }else {
            Logger.getInstance().error("Paragem ja existe: " + stop.getCode());//Logger
        }
    }

    public void addRoute(Stop stopStart, Stop stopEnd, Route route) {
        if (stopsMap.containsKey(stopStart.getCode()) && stopsMap.containsKey(stopEnd.getCode())) {
            graph.insertEdge(stopStart, stopEnd, route);
            stopStart.addRoute(route);// Adiciona a rota à paragem de início
            stopEnd.addRoute(route);// Adiciona a rota à paragem de fim
            Logger.getInstance().info("Rota adicionada: " + stopStart.getCode() + " -> " + stopEnd.getCode());//Logger
        } else {
            Logger.getInstance().error("A Criacao Desta Rota Falhou: Stops nao foram encontrados - " + stopStart.getCode() + " or " + stopEnd.getCode());//Logger
        }
    }


    public List<Stop> getStopsWithinNRoutes(String stopCode, int n) {
        List<Stop> result = new ArrayList<>();
        Stop startStop = getStopByCode(stopCode);

        if (startStop == null) {
            Logger.getInstance().error("Stop not found for code: " + stopCode);//Logger
            throw new IllegalArgumentException("Paragem não encontrada.");
        }
        Logger.getInstance().info("Procurar paragens dentro de "+n+" rotas desde :"+stopCode);//Logger
        // Usar um conjunto para evitar duplicatas
        Queue<Stop> queue = new LinkedList<>();
        Set<Stop> visited = new HashSet<>();
        queue.add(startStop);
        visited.add(startStop);

        int currentLevel = 0;

        while (!queue.isEmpty() && currentLevel < n) {
            int size = queue.size();
            for (int i = 0; i < size; i++) {
                Stop currentStop = queue.poll();
                for (Route route : currentStop.getRoutes()) {
                    Stop nextStop = getStopByCode(route.getStopCodeEnd());
                    if (nextStop != null && !visited.contains(nextStop)) {
                        visited.add(nextStop);
                        queue.add(nextStop);
                        result.add(nextStop);
                    }
                }
            }
            currentLevel++;
        }

        return result;
    }


        public Stop getStopByCode(String code) {
            return stopsMap.get(code);
        }

        public GraphEdgeList<Stop, Route> getGraph() {
            return graph;
        }

        public Map<String, Stop> getStopMap()
        {
            return this.stopsMap;
        }

        public Vertex<Stop> getVertexByStop(Stop stop) {
        return stopVertexMap.get(stop);
    }

}

