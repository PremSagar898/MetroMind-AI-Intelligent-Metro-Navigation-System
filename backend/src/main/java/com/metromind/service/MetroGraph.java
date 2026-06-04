package com.metromind.service;

import com.metromind.model.Route;
import com.metromind.model.Station;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * Metro network modeled as an undirected weighted graph.
 * Each node is a station ID.
 * Each edge is a Route with weight = estimatedMinutes + congestionPenalty.
 *
 * Dijkstra's algorithm finds the shortest (lowest-cost) path.
 */
@Component
public class MetroGraph {

    // adjacencyList: stationId -> list of (neighborStationId, routeObject)
    private final Map<Integer, List<Edge>> adjacencyList = new HashMap<>();

    public void clear() {
        adjacencyList.clear();
    }

    public void addEdge(Station source, Station destination, Route route) {
        int src = source.getId();
        int dst = destination.getId();
        adjacencyList.computeIfAbsent(src, k -> new ArrayList<>())
                     .add(new Edge(dst, route));
        adjacencyList.computeIfAbsent(dst, k -> new ArrayList<>())
                     .add(new Edge(src, route));
    }

    /**
     * Dijkstra shortest path.
     * Returns the ordered list of station IDs from source to destination.
     * Returns empty list if no path found.
     */
    public List<Integer> dijkstra(int sourceId, int destinationId,
                                   Map<Integer, Double> congestionWeights) {

        Map<Integer, Double> dist       = new HashMap<>();
        Map<Integer, Integer> prev      = new HashMap<>();
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingDouble(a -> a[1]));

        adjacencyList.keySet().forEach(id -> dist.put(id, Double.MAX_VALUE));
        dist.put(sourceId, 0.0);
        pq.offer(new int[]{sourceId, 0});

        while (!pq.isEmpty()) {
            int[] curr = pq.poll();
            int u = curr[0];
            double d = curr[1];

            if (d > dist.get(u)) continue;
            if (u == destinationId) break;

            List<Edge> neighbors = adjacencyList.getOrDefault(u, Collections.emptyList());
            for (Edge edge : neighbors) {
                double baseWeight   = edge.route.getEstimatedMinutes();
                double congestion   = congestionWeights.getOrDefault(edge.neighborId, 1.0);
                double interchangeP = edge.route.getDestinationStation().getIsInterchange() ? 5.0 : 0.0;
                double totalWeight  = baseWeight * congestion + interchangeP;

                double newDist = dist.get(u) + totalWeight;
                if (newDist < dist.get(edge.neighborId)) {
                    dist.put(edge.neighborId, newDist);
                    prev.put(edge.neighborId, u);
                    pq.offer(new int[]{edge.neighborId, (int) newDist});
                }
            }
        }

        return reconstructPath(prev, sourceId, destinationId);
    }

    private List<Integer> reconstructPath(Map<Integer, Integer> prev, int src, int dst) {
        List<Integer> path = new ArrayList<>();
        for (Integer at = dst; at != null; at = prev.get(at)) {
            path.add(at);
            if (at.equals(src)) break;
        }
        if (path.isEmpty() || !path.get(path.size() - 1).equals(src)) {
            return Collections.emptyList();
        }
        Collections.reverse(path);
        return path;
    }

    public Map<Integer, List<Edge>> getAdjacencyList() {
        return adjacencyList;
    }

    public record Edge(int neighborId, Route route) {}
}
