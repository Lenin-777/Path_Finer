package com.pathfinder;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;

import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * Main HTTP Server for Path Finder Application
 * Serves web interface and provides REST API for shortest path finding
 */
public class PathFinderServer {
    private static final int PORT = 8080;
    private static final String WEB_ROOT = "web";
    private Graph graph;
    private DijkstraAlgorithm dijkstra;

    public PathFinderServer() {
        this.graph = new Graph();
        LocationLoader.loadSampleData(graph);
        this.dijkstra = new DijkstraAlgorithm(graph);
    }

    /**
     * Start the HTTP server
     */
    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("localhost", PORT), 0);

        // Route handlers
        server.createContext("/", new HomeHandler());
        server.createContext("/api/locations", new LocationsHandler());
        server.createContext("/api/graph", new GraphHandler());
        server.createContext("/api/shortest-path", new ShortestPathHandler());
        server.createContext("/static/", new StaticFileHandler());

        server.setExecutor(null); // Use default executor
        server.start();

        System.out.println("Server started on http://localhost:" + PORT);
        System.out.println("Open your browser at http://localhost:" + PORT);
    }

    /**
     * Handler for home page (/)
     */
    private class HomeHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String path = WEB_ROOT + "/index.html";
                byte[] response = Files.readAllBytes(Paths.get(path));

                exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            } catch (IOException e) {
                sendErrorResponse(exchange, 404, "File not found");
            }
            exchange.close();
        }
    }

    /**
     * Handler for locations API (/api/locations)
     */
    private class LocationsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            
            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            for (Location loc : graph.getAllLocations()) {
                if (!first) json.append(",");
                json.append("{\"id\":\"").append(loc.getId())
                    .append("\",\"name\":\"").append(loc.getName())
                    .append("\",\"lat\":").append(loc.getLatitude())
                    .append(",\"lon\":").append(loc.getLongitude())
                    .append("}");
                first = false;
            }
            json.append("]");

            byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        }
    }

    /**
     * Handler for full graph API (/api/graph)
     */
    private class GraphHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            StringBuilder json = new StringBuilder("{");
            json.append("\"nodes\":").append(buildNodesJson()).append(",");
            json.append("\"edges\":").append(buildEdgesJson()).append("}");

            byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
            exchange.sendResponseHeaders(200, response.length);
            exchange.getResponseBody().write(response);
            exchange.close();
        }
    }

    /**
     * Handler for shortest path API (/api/shortest-path)
     * Expects: ?from=sourceId&to=destinationId
     */
    private class ShortestPathHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String query = exchange.getRequestURI().getQuery();
                if (query == null) {
                    sendErrorResponse(exchange, 400, "Missing query parameters");
                    return;
                }

                // Parse query parameters
                String sourceId = null;
                String destinationId = null;

                for (String param : query.split("&")) {
                    String[] parts = param.split("=");
                    if (parts.length == 2) {
                        if (parts[0].equals("from")) {
                            sourceId = parts[1];
                        } else if (parts[0].equals("to")) {
                            destinationId = parts[1];
                        }
                    }
                }

                if (sourceId == null || destinationId == null) {
                    sendErrorResponse(exchange, 400, "Missing from or to parameter");
                    return;
                }

                // Validate locations exist
                if (!graph.containsLocation(sourceId) || !graph.containsLocation(destinationId)) {
                    sendErrorResponse(exchange, 404, "Location not found");
                    return;
                }

                // Find shortest path
                DijkstraAlgorithm.PathResult result = dijkstra.findShortestPath(sourceId, destinationId);

                // Build JSON response
                StringBuilder json = new StringBuilder("{");
                json.append("\"found\":").append(result.isPathFound()).append(",");
                json.append("\"distance\":").append(result.totalDistance).append(",");
                json.append("\"path\":[");

                boolean first = true;
                for (Location loc : result.path) {
                    if (!first) json.append(",");
                    json.append("{\"id\":\"").append(loc.getId())
                        .append("\",\"name\":\"").append(loc.getName())
                        .append("\",\"lat\":").append(loc.getLatitude())
                        .append(",\"lon\":").append(loc.getLongitude())
                        .append("}");
                    first = false;
                }

                json.append("],");
                json.append("\"waypoints\":").append(buildWaypointsJson(result.path)).append(",");
                json.append("\"segments\":").append(buildSegmentsJson(result.path)).append("}");

                byte[] response = json.toString().getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);

            } catch (Exception e) {
                sendErrorResponse(exchange, 500, "Internal server error: " + e.getMessage());
            }
            exchange.close();
        }
    }

    /**
     * Handler for static files (CSS, JS)
     */
    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                String path = exchange.getRequestURI().getPath();
                path = path.substring("/static/".length()); // Remove /static/ prefix
                String filePath = WEB_ROOT + "/" + path;

                byte[] response = Files.readAllBytes(Paths.get(filePath));

                String contentType = getContentType(filePath);
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, response.length);
                exchange.getResponseBody().write(response);
            } catch (IOException e) {
                sendErrorResponse(exchange, 404, "File not found");
            }
            exchange.close();
        }

        private String getContentType(String filePath) {
            if (filePath.endsWith(".css")) return "text/css";
            if (filePath.endsWith(".js")) return "application/javascript";
            if (filePath.endsWith(".json")) return "application/json";
            return "text/plain";
        }
    }

    /**
     * Send error response
     */
    private static void sendErrorResponse(HttpExchange exchange, int code, String message) throws IOException {
        String response = "{\"error\":\"" + message + "\"}";
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(code, bytes.length);
        exchange.getResponseBody().write(bytes);
    }

    private String buildNodesJson() {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Location loc : graph.getAllLocations()) {
            if (!first) {
                json.append(",");
            }
            json.append("{")
                .append("\"id\":\"").append(loc.getId()).append("\",")
                .append("\"name\":\"").append(loc.getName()).append("\",")
                .append("\"lat\":").append(loc.getLatitude()).append(",")
                .append("\"lon\":").append(loc.getLongitude())
                .append("}");
            first = false;
        }

        json.append("]");
        return json.toString();
    }

    private String buildEdgesJson() {
        StringBuilder json = new StringBuilder("[");
        boolean first = true;

        for (Edge edge : graph.getAllEdges()) {
            if (!first) {
                json.append(",");
            }
            json.append("{")
                .append("\"sourceId\":\"").append(edge.getSource().getId()).append("\",")
                .append("\"sourceName\":\"").append(edge.getSource().getName()).append("\",")
                .append("\"targetId\":\"").append(edge.getDestination().getId()).append("\",")
                .append("\"targetName\":\"").append(edge.getDestination().getName()).append("\",")
                .append("\"distance\":").append(edge.getDistance())
                .append("}");
            first = false;
        }

        json.append("]");
        return json.toString();
    }

    private String buildWaypointsJson(java.util.List<Location> path) {
        StringBuilder json = new StringBuilder("[");
        double cumulativeDistance = 0.0;

        for (int i = 0; i < path.size(); i++) {
            Location current = path.get(i);
            double legDistance = 0.0;
            String previousName = null;

            if (i > 0) {
                Location previous = path.get(i - 1);
                previousName = previous.getName();
                legDistance = graph.getDistanceBetween(previous.getId(), current.getId());
                if (legDistance < 0) {
                    legDistance = 0.0;
                }
                cumulativeDistance += legDistance;
            }

            if (i > 0) {
                json.append(",");
            }

            json.append("{")
                .append("\"index\":").append(i + 1).append(",")
                .append("\"id\":\"").append(current.getId()).append("\",")
                .append("\"name\":\"").append(current.getName()).append("\",")
                .append("\"lat\":").append(current.getLatitude()).append(",")
                .append("\"lon\":").append(current.getLongitude()).append(",")
                .append("\"legDistance\":").append(legDistance).append(",")
                .append("\"cumulativeDistance\":").append(cumulativeDistance).append(",")
                .append("\"type\":\"")
                .append(i == 0 ? "start" : (i == path.size() - 1 ? "end" : "waypoint"))
                .append("\"");

            if (previousName != null) {
                json.append(",\"from\":\"").append(previousName).append("\"");
            }

            json.append("}");
        }

        json.append("]");
        return json.toString();
    }

    private String buildSegmentsJson(java.util.List<Location> path) {
        StringBuilder json = new StringBuilder("[");

        for (int i = 1; i < path.size(); i++) {
            Location previous = path.get(i - 1);
            Location current = path.get(i);
            double segmentDistance = graph.getDistanceBetween(previous.getId(), current.getId());

            if (i > 1) {
                json.append(",");
            }

            json.append("{")
                .append("\"fromId\":\"").append(previous.getId()).append("\",")
                .append("\"fromName\":\"").append(previous.getName()).append("\",")
                .append("\"toId\":\"").append(current.getId()).append("\",")
                .append("\"toName\":\"").append(current.getName()).append("\",")
                .append("\"distance\":").append(segmentDistance < 0 ? 0.0 : segmentDistance)
                .append("}");
        }

        json.append("]");
        return json.toString();
    }

    /**
     * Main method to start the server
     */
    public static void main(String[] args) {
        try {
            PathFinderServer server = new PathFinderServer();
            server.start();
        } catch (IOException e) {
            System.err.println("Error starting server: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
