package com.pathfinder;

import java.util.*;

/**
 * Represents a weighted, undirected graph of locations
 */
public class Graph {
    private Map<String, Location> locations;
    private Map<String, List<Edge>> adjacencyList;

    public Graph() {
        this.locations = new HashMap<>();
        this.adjacencyList = new HashMap<>();
    }

    /**
     * Add a location to the graph
     */
    public void addLocation(Location location) {
        locations.put(location.getId(), location);
        adjacencyList.putIfAbsent(location.getId(), new ArrayList<>());
    }

    /**
     * Add an edge between two locations (undirected)
     */
    public void addEdge(String sourceId, String destId, double distance) {
        Location source = locations.get(sourceId);
        Location destination = locations.get(destId);

        if (source != null && destination != null) {
            adjacencyList.get(sourceId).add(new Edge(source, destination, distance));
            adjacencyList.get(destId).add(new Edge(destination, source, distance));
        }
    }

    public Location getLocation(String id) {
        return locations.get(id);
    }

    public List<Edge> getEdges(String locationId) {
        return adjacencyList.getOrDefault(locationId, new ArrayList<>());
    }

    public double getDistanceBetween(String sourceId, String destinationId) {
        for (Edge edge : getEdges(sourceId)) {
            if (edge.getDestination().getId().equals(destinationId)) {
                return edge.getDistance();
            }
        }
        return -1;
    }

    public List<Edge> getAllEdges() {
        List<Edge> uniqueEdges = new ArrayList<>();
        Set<String> seen = new HashSet<>();

        for (Map.Entry<String, List<Edge>> entry : adjacencyList.entrySet()) {
            for (Edge edge : entry.getValue()) {
                String sourceId = edge.getSource().getId();
                String destinationId = edge.getDestination().getId();
                String key = sourceId.compareTo(destinationId) < 0
                    ? sourceId + "|" + destinationId
                    : destinationId + "|" + sourceId;

                if (seen.add(key)) {
                    uniqueEdges.add(edge);
                }
            }
        }

        return uniqueEdges;
    }

    public Collection<Location> getAllLocations() {
        return locations.values();
    }

    public boolean containsLocation(String id) {
        return locations.containsKey(id);
    }
}
