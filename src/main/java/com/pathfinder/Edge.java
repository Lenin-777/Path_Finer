package com.pathfinder;

/**
 * Represents an edge (connection) between two locations
 * Contains distance/weight between locations
 */
public class Edge {
    private Location source;
    private Location destination;
    private double distance;

    public Edge(Location source, Location destination, double distance) {
        this.source = source;
        this.destination = destination;
        this.distance = distance;
    }

    public Location getSource() {
        return source;
    }

    public Location getDestination() {
        return destination;
    }

    public double getDistance() {
        return distance;
    }

    @Override
    public String toString() {
        return source.getName() + " -> " + destination.getName() + " (" + distance + " km)";
    }
}
