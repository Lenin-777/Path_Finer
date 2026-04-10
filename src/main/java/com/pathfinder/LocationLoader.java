package com.pathfinder;

/**
 * Initializes the sample graph with locations in Hyderabad and Warangal area
 */
public class LocationLoader {
    
    public static void loadSampleData(Graph graph) {
        // Add locations with their coordinates
        // Hyderabad area locations
        graph.addLocation(new Location("tankbund", "Tank Bund", 17.3850, 78.4867));
        graph.addLocation(new Location("vasai", "Vasai College", 17.4488, 78.3893));
        graph.addLocation(new Location("osmancity", "Osman City", 17.3645, 78.4735));
        graph.addLocation(new Location("charminar", "Charminar", 17.3600, 78.4789));
        graph.addLocation(new Location("hitech", "Hitech City", 17.4411, 78.4277));
        graph.addLocation(new Location("gachibowli", "Gachibowli", 17.4412, 78.4272));
        graph.addLocation(new Location("uppal", "Uppal", 17.3969, 78.5273));
        graph.addLocation(new Location("dilsukh", "Dilsukhnagar", 17.4068, 78.5096));
        
        // Warangal area locations
        graph.addLocation(new Location("warangal", "Warangal City", 17.9689, 79.5941));
        graph.addLocation(new Location("bheemini", "Bheemini", 17.5200, 78.8000));
        graph.addLocation(new Location("jangaon", "Jangaon", 17.6100, 79.0500));
        graph.addLocation(new Location("hanmakonda", "Hanmakonda", 17.9600, 79.5300));
        
        // Add edges (connections between locations) with distances in km
        // Hyderabad inner circle
        graph.addEdge("tankbund", "osmancity", 3.5);
        graph.addEdge("tankbund", "charminar", 2.8);
        graph.addEdge("osmancity", "charminar", 2.2);
        graph.addEdge("charminar", "uppal", 15.6);
        graph.addEdge("uppal", "dilsukh", 5.2);
        graph.addEdge("dilsukh", "hitech", 12.3);
        graph.addEdge("hitech", "gachibowli", 0.2);
        
        // Connections to Vasai College
        graph.addEdge("tankbund", "vasai", 8.5);
        graph.addEdge("osmancity", "vasai", 7.1);
        graph.addEdge("charminar", "vasai", 8.9);
        graph.addEdge("hitech", "vasai", 12.4);
        
        // Routes to Warangal
        graph.addEdge("dilsukh", "bheemini", 42.5);
        graph.addEdge("uppal", "bheemini", 48.3);
        graph.addEdge("bheemini", "jangaon", 25.6);
        graph.addEdge("jangaon", "hanmakonda", 35.2);
        graph.addEdge("hanmakonda", "warangal", 8.4);
        graph.addEdge("bheemini", "warangal", 62.3);
        
        // Alternative routes
        graph.addEdge("vasai", "bheemini", 55.7);
        graph.addEdge("hitech", "jangaon", 78.5);
        graph.addEdge("gachibowli", "jangaon", 79.2);
    }
}
