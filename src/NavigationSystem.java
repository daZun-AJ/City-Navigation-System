import java.util.*;

public class NavigationSystem {

    static class Edge {
        int destination;
        int distance;

        Edge(int destination, int distance) {
            this.destination = destination;
            this.distance = distance;
        }

        @Override
        public String toString() {
            return "→" + destination + "(" + distance + "km)";
        }
    }

    private int vertices;
    private boolean isDirected;
    private List<List<Edge>> adjacencyList;
    private Map<String, Integer> cityToIndex;
    private Map<Integer, String> indexToCity;

    // Constructor
    public NavigationSystem(int vertices, boolean isDirected) {
        this.vertices = vertices;
        this.isDirected = isDirected;

        adjacencyList = new ArrayList<>();
        for (int i = 0; i < vertices; i++) {
            adjacencyList.add(new ArrayList<>());
        }

        cityToIndex = new HashMap<>();
        indexToCity = new HashMap<>();

        System.out.println("Created " + (isDirected ? "directed": "undirected") + " navigation graph with " + vertices + " cities");
    }

    // Add city with name mapping
    public void addCity(String cityName, int index) {
        if (index < 0 || index >= vertices) {
            System.out.println("Error: index " + index + " is out of bounds (0–" + (vertices - 1) + ")");
            return;
        }
        cityToIndex.put(cityName, index);
        indexToCity.put(index, cityName);

        System.out.println("Added city: " + cityName + "(index: " + index + ")");
    }

    // Add weighted edge
    public void addWeightedEdge(int source, int destination, int weight) {
        adjacencyList.get(source).add(new Edge(destination, weight));
        if (!isDirected) {
            adjacencyList.get(destination).add(new Edge(source, weight));
        }
    }

    // Add road using city names
    public void addRoad(String city1, String city2, int distance) {
        Integer index1 = cityToIndex.get(city1);
        Integer index2 = cityToIndex.get(city2);

        if (index1 == null) {
            System.out.println("Error: City " + city1 + " not found");
            return;
        }

        if (index2 == null) {
            System.out.println("Error: City " + city2 + " not found");
            return;
        }

        addWeightedEdge(index1, index2, distance);
        System.out.println("Added road: " + city1 + " ↔ " + city2 + " (" + distance + " km)");
    }

    // Display the graph
    public void display() {
        System.out.println("\nNAVIGATION SYSTEM MAP");

        for (int i = 0; i < vertices; i++) {
            String cityName = indexToCity.getOrDefault(i, "City" + i);
            System.out.println(cityName + " [" + i + "]: ");
            for (Edge edge: adjacencyList.get(i)) {
                String neighborName = indexToCity.getOrDefault(edge.destination, "City" + edge.destination);
                System.out.println("→ " + neighborName + "(" + edge.distance + " km)");
            }
            System.out.println();
        }
    }

    // Get neighbors of a city
    public List<Edge> getNeighbors(String city) {
        Integer index = cityToIndex.get(city);

        if (index == null) {
            System.out.println("Error: City " + city + " not found");
            return new ArrayList<>();
        }

        List<Edge> raw = adjacencyList.get(index);
        List<Edge> named = new ArrayList<>();

        for (Edge e : raw) {
            final int dest = e.destination;
            final int dist = e.distance;

            named.add(new Edge(dest, dist) {
                @Override
                public String toString() {
                    String name = indexToCity.getOrDefault(dest, "City" + dest);
                    return "→" + name + "(" + dist + "km)";
                }
            });
        }

        return named;
    }







    // Part 02 - Dijkstra's shortest path
    public void findShortestPath(String startCity, String endCity) {
        Integer startIdx = cityToIndex.get(startCity);
        Integer endIdx = cityToIndex.get(endCity);

        if (startIdx == null) {
            System.out.println("Error: City " + startCity + " not found");
            return;
        }

        if (endIdx == null) {
            System.out.println("Error: City " + endCity + " not found");
            return;
        }

        int[] dist = new int[vertices];
        int[] prev = new int[vertices];
        boolean[] visited = new boolean[vertices];

        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(prev, -1);
        dist[startIdx] = 0;

        // Min-heap - [distance, vertexIndex]
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, startIdx});

        while (!pq.isEmpty()) {
            int[] current = pq.poll();
            int currDist = current[0];
            int u = current[1];

            if (visited[u]) continue;
            visited[u] = true;

            if (u == endIdx) break;

            for (Edge edge : adjacencyList.get(u)) {
                int v = edge.destination;
                int newDist = currDist + edge.distance;
                if (!visited[v] && newDist < dist[v]) {
                    dist[v] = newDist;
                    prev[v] = u;
                    pq.offer(new int[]{newDist, v});
                }
            }
        }

        if (dist[endIdx] == Integer.MAX_VALUE) {
            System.out.println("❌ No path found from " + startCity + " to " + endCity);
            return;
        }

        // Reconstruct path
        List<String> path = new ArrayList<>();
        for (int at = endIdx; at != -1; at = prev[at]) {
            path.add(indexToCity.getOrDefault(at, "City" + at));
        }
        Collections.reverse(path);

        System.out.println("✅ Shortest distance: " + dist[endIdx] + " km");
        System.out.println("Path: " + String.join(" → ", path));
    }







    // Part 3: DFS — find all paths
    public void findAllPaths(String startCity, String endCity) {
        Integer startIdx = cityToIndex.get(startCity);
        Integer endIdx   = cityToIndex.get(endCity);

        if (startIdx == null) { System.out.println("Error: City '" + startCity + "' not found."); return; }
        if (endIdx   == null) { System.out.println("Error: City '" + endCity   + "' not found."); return; }

        List<List<String>> allPaths = new ArrayList<>();
        boolean[] visited = new boolean[vertices];
        List<String> currentPath = new ArrayList<>();

        currentPath.add(indexToCity.getOrDefault(startIdx, "City" + startIdx));
        visited[startIdx] = true;

        dfsAllPaths(startIdx, endIdx, visited, currentPath, allPaths);

        System.out.println("Found " + allPaths.size() + " paths:");
        for (int i = 0; i < allPaths.size(); i++) {
            System.out.println("Path " + (i + 1) + ": " + String.join(" → ", allPaths.get(i)));
        }
    }

    private void dfsAllPaths(int current, int end, boolean[] visited,
                             List<String> currentPath, List<List<String>> allPaths) {
        if (current == end) {
            allPaths.add(new ArrayList<>(currentPath));
            return;
        }

        for (Edge edge : adjacencyList.get(current)) {
            int next = edge.destination;
            if (!visited[next]) {
                visited[next] = true;
                currentPath.add(indexToCity.getOrDefault(next, "City" + next));

                dfsAllPaths(next, end, visited, currentPath, allPaths);

                // Backtrack
                currentPath.remove(currentPath.size() - 1);
                visited[next] = false;
            }
        }
    }







    // Part 4: BFS — path with minimum stops
    public void findPathWithMinStops(String startCity, String endCity) {
        Integer startIdx = cityToIndex.get(startCity);
        Integer endIdx   = cityToIndex.get(endCity);

        if (startIdx == null || endIdx == null) {
            System.out.println("Error: City not found.");
            return;
        }

        int[] prev = new int[vertices];
        boolean[] visited = new boolean[vertices];
        Arrays.fill(prev, -1);

        Queue<Integer> queue = new LinkedList<>();
        queue.offer(startIdx);
        visited[startIdx] = true;
        boolean found = false;

        while (!queue.isEmpty()) {
            int u = queue.poll();
            if (u == endIdx) { found = true; break; }
            for (Edge edge : adjacencyList.get(u)) {
                int v = edge.destination;
                if (!visited[v]) {
                    visited[v] = true;
                    prev[v] = u;
                    queue.offer(v);
                }
            }
        }

        if (!found) {
            System.out.println("❌ No path found from " + startCity + " to " + endCity);
            return;
        }

        List<String> path = new ArrayList<>();
        for (int at = endIdx; at != -1; at = prev[at]) {
            path.add(indexToCity.getOrDefault(at, "City" + at));
        }
        Collections.reverse(path);

        System.out.println("Shortest route by stops: " + (path.size() - 2) + " stop(s)");
        System.out.println("Path: " + String.join(" → ", path));
    }






    // Part 4: Find all cities within a given distance
    public void findCitiesWithinDistance(String startCity, int maxDistance) {
        Integer startIdx = cityToIndex.get(startCity);
        if (startIdx == null) {
            System.out.println("Error: City '" + startCity + "' not found.");
            return;
        }

        int[] dist = new int[vertices];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[startIdx] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, startIdx});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int d = cur[0], u = cur[1];
            if (d > dist[u]) continue;
            for (Edge edge : adjacencyList.get(u)) {
                int v = edge.destination;
                int nd = d + edge.distance;
                if (nd < dist[v]) {
                    dist[v] = nd;
                    pq.offer(new int[]{nd, v});
                }
            }
        }

        List<String> reachable = new ArrayList<>();
        for (int i = 0; i < vertices; i++) {
            if (i != startIdx && dist[i] <= maxDistance) {
                reachable.add(indexToCity.getOrDefault(i, "City" + i));
            }
        }

        System.out.println("Cities within " + maxDistance + " km from " + startCity + ": " + reachable);
    }


    // Part 4: Calculate trip cost
    public double calculateTripCost(String startCity, String endCity, double costPerKm) {
        Integer startIdx = cityToIndex.get(startCity);
        Integer endIdx   = cityToIndex.get(endCity);

        if (startIdx == null || endIdx == null) return -1;

        int[] dist = new int[vertices];
        boolean[] visited = new boolean[vertices];
        Arrays.fill(dist, Integer.MAX_VALUE);
        dist[startIdx] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, startIdx});

        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int d = cur[0], u = cur[1];
            if (visited[u]) continue;
            visited[u] = true;
            if (u == endIdx) break;
            for (Edge edge : adjacencyList.get(u)) {
                int v = edge.destination;
                int nd = d + edge.distance;
                if (!visited[v] && nd < dist[v]) {
                    dist[v] = nd;
                    pq.offer(new int[]{nd, v});
                }
            }
        }

        if (dist[endIdx] == Integer.MAX_VALUE) return -1;
        return dist[endIdx] * costPerKm;
    }


    // Part 4: Add one-way road (directed edge only)
    public void addOneWayRoad(String fromCity, String toCity, int distance) {
        Integer fromIdx = cityToIndex.get(fromCity);
        Integer toIdx   = cityToIndex.get(toCity);

        if (fromIdx == null) { System.out.println("Error: City '" + fromCity + "' not found."); return; }
        if (toIdx   == null) { System.out.println("Error: City '" + toCity   + "' not found."); return; }

        adjacencyList.get(fromIdx).add(new Edge(toIdx, distance));
        System.out.println("Added one-way road: " + fromCity + " → " + toCity + " (" + distance + " km)");
    }
}