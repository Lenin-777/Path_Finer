# Shortest Path Finder - Course Project

A web-based shortest path finder using **Dijkstra's Algorithm** for finding the shortest distance between locations.

## Project Structure

```
Path_Finer/
├── src/
│   └── main/
│       └── java/
│           └── com/pathfinder/
│               ├── Location.java           # Location node representation
│               ├── Edge.java              # Connection between locations
│               ├── Graph.java             # Graph data structure
│               ├── DijkstraAlgorithm.java # Shortest path implementation
│               ├── LocationLoader.java    # Sample data loader
│               └── PathFinderServer.java  # HTTP server & API endpoints
├── web/
│   ├── index.html                         # Main UI
│   ├── styles.css                         # Styling
│   └── app.js                             # Frontend logic
└── README.md                              # This file
```

## Features

✅ **Dijkstra's Algorithm Implementation**
- Efficient shortest path finding
- Works with weighted graphs
- Guaranteed optimal solution

✅ **Web Interface**
- Simple, intuitive UI
- Real-time path visualization
- Interactive map with Leaflet.js & OpenStreetMap

✅ **REST API**
- `/api/locations` - Get all available locations
- `/api/shortest-path?from=X&to=Y` - Find shortest path

✅ **Sample Locations**
- Hyderabad area (Tank Bund, Vasai College, Hitech City, etc.)
- Warangal area (direct connections)
- Pre-configured routes with realistic distances

## How to Run

### Prerequisites
- Java JDK 8 or higher
- No external dependencies (uses Java built-in HttpServer)

### Compilation

**Windows:**
```bash
cd Path_Finer
javac -d bin src/main/java/com/pathfinder/*.java
```

**Linux/Mac:**
```bash
cd Path_Finer
javac -d bin src/main/java/com/pathfinder/*.java
```

### Running the Server

After compilation:

**Windows:**
```bash
java -cp bin com.pathfinder.PathFinderServer
```

**Linux/Mac:**
```bash
java -cp bin com.pathfinder.PathFinderServer
```

The server will start on: **http://localhost:8080**

## Usage

1. Open http://localhost:8080 in your browser
2. Select a starting location from the "From Location" dropdown
3. Select a destination from the "To Location" dropdown
4. Click "Find Shortest Path"
5. View the route on the map and details in the results panel

## Algorithm Explanation - Dijkstra's Algorithm

The [DijkstraAlgorithm.java](src/main/java/com/pathfinder/DijkstraAlgorithm.java) implements:

**Time Complexity:** O((V + E) log V) with priority queue
- V = number of vertices (locations)
- E = number of edges (connections)

**Space Complexity:** O(V + E)

**How it works:**
1. Start with source node, distance = 0
2. All other nodes have distance = infinity
3. Process node with smallest unvisited distance
4. Update distances to neighbors if shorter path found
5. Repeat until destination is reached or all nodes visited

See [DijkstraAlgorithm.java](src/main/java/com/pathfinder/DijkstraAlgorithm.java) for implementation details.

## API Examples

### Get All Locations
```bash
curl http://localhost:8080/api/locations
```

**Response:**
```json
[
  {
    "id": "tankbund",
    "name": "Tank Bund",
    "lat": 17.3850,
    "lon": 78.4867
  },
  ...
]
```

### Find Shortest Path
```bash
curl "http://localhost:8080/api/shortest-path?from=tankbund&to=warangal"
```

**Response:**
```json
{
  "found": true,
  "distance": 125.5,
  "path": [
    {"id": "tankbund", "name": "Tank Bund", "lat": 17.3850, "lon": 78.4867},
    {"id": "uppal", "name": "Uppal", "lat": 17.3969, "lon": 78.5273},
    ...
    {"id": "warangal", "name": "Warangal City", "lat": 17.9689, "lon": 79.5941}
  ]
}
```

## Sample Locations

### Hyderabad Area
- Tank Bund
- Vasai College
- Osman City
- Charminar
- Hitech City
- Gachibowli
- Uppal
- Dilsukhnagar

### Warangal Area
- Warangal City
- Bheemini
- Jangaon
- Hanmakonda

## Customization

### Add New Locations

Edit [LocationLoader.java](src/main/java/com/pathfinder/LocationLoader.java):

```java
graph.addLocation(new Location("id", "Name", latitude, longitude));
```

### Add Connections

```java
graph.addEdge("location1_id", "location2_id", distance_in_km);
```

### Change Server Port

Edit [PathFinderServer.java](src/main/java/com/pathfinder/PathFinderServer.java):

```java
private static final int PORT = 8080; // Change this
```

## Course Requirements

✅ **Algorithm:** Dijkstra's Shortest Path Algorithm
✅ **Data Structure:** Graph (Adjacency List)
✅ **Complexity Analysis:** O((V + E) log V)
✅ **Real-world Application:** Location routing
✅ **Web Interface:** Interactive UI with map visualization
✅ **Java Implementation:** Core algorithm in pure Java

## Troubleshooting

**Port 8080 already in use?**
- Change PORT in [PathFinderServer.java](src/main/java/com/pathfinder/PathFinderServer.java)
- Or kill the process using port 8080

**Map not loading?**
- Check internet connection (needs OpenStreetMap tiles)
- Check browser console for errors

**No route found?**
- Locations might not be connected
- Add more edges in LocationLoader

## Future Enhancements

- [ ] Add more locations/cities
- [ ] Real GPS/Google Maps integration
- [ ] A* Algorithm option
- [ ] Distance matrix visualization
- [ ] Save favorite routes
- [ ] Mobile app version

## Author Notes

This project demonstrates:
- Graph data structure implementation
- Algorithm design and analysis
- Web server development in Java
- Frontend-backend integration
- REST API design

Perfect for DSA (Design & Analysis of Algorithms) course projects!

---

**For questions or modifications, feel free to ask!**
