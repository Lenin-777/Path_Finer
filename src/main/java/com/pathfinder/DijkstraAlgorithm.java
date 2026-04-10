package com.pathfinder;

import java.util.*;

/**
 * Implementation of Dijkstra's Shortest Path Algorithm
 * Finds the shortest path between two locations in a weighted graph
 */
public class DijkstraAlgorithm {
    private Graph graph;
    private Map<String, Double> distances;
    private Map<String, String> previousNodes;
    private Set<String> visited;

    public DijkstraAlgorithm(Graph graph) {
        this.graph = graph;
    }

    /**
     * Find the shortest path from source to destination
     * Returns a PathResult containing the path and total distance
     */
    public PathResult findShortestPath(String sourceId, String destinationId) {
        // Initialize data structures
        distances = new HashMap<>();
        previousNodes = new HashMap<>();
        visited = new HashSet<>();

        // Initialize all distances to infinity except source
        for (Location loc : graph.getAllLocations()) {
            distances.put(loc.getId(), Double.MAX_VALUE);
        }
        distances.put(sourceId, 0.0);

        // Priority queue to always process the node with smallest distance
        PriorityQueue<String> pq = new PriorityQueue<>(
            Comparator.comparingDouble(distances::get)
        );
        pq.offer(sourceId);

        // Dijkstra's algorithm main loop
        while (!pq.isEmpty()) {
            String currentId = pq.poll();

            if (visited.contains(currentId)) {
                continue;
            }

            visited.add(currentId);

            // If we reached destination, we can stop
            if (currentId.equals(destinationId)) {
                break;
            }

            // Check all neighbors
            for (Edge edge : graph.getEdges(currentId)) {
                String neighborId = edge.getDestination().getId();

                if (!visited.contains(neighborId)) {
                    double newDistance = distances.get(currentId) + edge.getDistance();

                    // If we found a shorter path, update it
                    if (newDistance < distances.get(neighborId)) {
                        distances.put(neighborId, newDistance);
                        previousNodes.put(neighborId, currentId);
                        pq.offer(neighborId);
                    }
                }
            }
        }

        // Reconstruct the path
        return buildPath(sourceId, destinationId);
    }

    /**
     * Reconstruct the path from source to destination
     */
    private PathResult buildPath(String sourceId, String destinationId) {
        List<Location> path = new ArrayList<>();
        String current = destinationId;

        // Check if destination is reachable
        if (distances.get(destinationId) == Double.MAX_VALUE) {
            return new PathResult(new ArrayList<>(), -1);
        }

        // Build path by backtracking through previousNodes
        while (current != null) {
            path.add(0, graph.getLocation(current));
            current = previousNodes.get(current);
        }

        double totalDistance = distances.get(destinationId);
        return new PathResult(path, totalDistance);
    }

    /**
     * Inner class to hold path results
     */
    public static class PathResult {
        public List<Location> path;
        public double totalDistance;

        public PathResult(List<Location> path, double totalDistance) {
            this.path = path;
            this.totalDistance = totalDistance;
        }

        public boolean isPathFound() {
            return totalDistance >= 0;
        }
    }
}
