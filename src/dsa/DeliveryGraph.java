package dsa;

import java.util.ArrayList;
import java.util.List;

/**
 * Weighted, undirected graph stored as an adjacency list.
 * Locations are nodes, roads are edges (weight = distance in km).
 * Used for: finding the shortest delivery route with Dijkstra's algorithm.
 * A road can be marked as blocked; blocked roads are ignored, so the route
 * is simply calculated again around them.
 *
 * Dijkstra: O((V + E) log V) with our own binary heap.
 */
public class DeliveryGraph {

    /** One road between two locations. Both directions share this object. */
    public static class Road {
        private final int a;
        private final int b;
        private final double km;
        private boolean blocked;

        Road(int a, int b, double km) {
            this.a = a;
            this.b = b;
            this.km = km;
        }

        public double getKm() { return km; }
        public boolean isBlocked() { return blocked; }
    }

    private static class Edge {
        final int to;
        final Road road;
        Edge(int to, Road road) { this.to = to; this.road = road; }
    }

    /** Result of a shortest path search. */
    public static class Route {
        private final boolean reachable;
        private final double distanceKm;
        private final SinglyLinkedList<String> path;

        Route(boolean reachable, double distanceKm, SinglyLinkedList<String> path) {
            this.reachable = reachable;
            this.distanceKm = distanceKm;
            this.path = path;
        }

        public boolean isReachable() { return reachable; }
        public double getDistanceKm() { return distanceKm; }
        public SinglyLinkedList<String> getPath() { return path; }

        @Override
        public String toString() {
            if (!reachable) return "No route available";
            StringBuilder sb = new StringBuilder();
            for (String stop : path) {
                if (sb.length() > 0) sb.append("  ->  ");
                sb.append(stop);
            }
            return sb.toString();
        }
    }

    private static class State {
        final int node;
        final double dist;
        State(int node, double dist) { this.node = node; this.dist = dist; }
    }

    private final List<String> names = new ArrayList<>();
    private final List<SinglyLinkedList<Edge>> adjacency = new ArrayList<>();
    private final List<Road> roads = new ArrayList<>();
    private final HashTable<String, Integer> indexOf = new HashTable<>();

    // ---------- building the map ----------

    public void addLocation(String name) {
        if (indexOf.containsKey(name)) return;
        indexOf.put(name, names.size());
        names.add(name);
        adjacency.add(new SinglyLinkedList<>());
    }

    public void addRoad(String from, String to, double km) {
        if (km <= 0) throw new IllegalArgumentException("Road length must be positive");
        int a = indexOrFail(from);
        int b = indexOrFail(to);
        if (findRoad(a, b) != null) return;           // already exists
        Road road = new Road(a, b, km);
        roads.add(road);
        adjacency.get(a).addLast(new Edge(b, road));
        adjacency.get(b).addLast(new Edge(a, road));
    }

    public boolean setRoadBlocked(String from, String to, boolean blocked) {
        Integer a = indexOf.get(from);
        Integer b = indexOf.get(to);
        if (a == null || b == null) return false;
        Road road = findRoad(a, b);
        if (road == null) return false;
        road.blocked = blocked;
        return true;
    }

    public boolean isRoadBlocked(String from, String to) {
        Integer a = indexOf.get(from);
        Integer b = indexOf.get(to);
        if (a == null || b == null) return false;
        Road road = findRoad(a, b);
        return road != null && road.blocked;
    }

    // ---------- queries ----------

    public boolean hasLocation(String name) { return indexOf.containsKey(name); }

    public List<String> getLocations() { return new ArrayList<>(names); }

    /** Every road as {from, to} names, for showing in the admin screen. */
    public List<String[]> getRoadList() {
        List<String[]> list = new ArrayList<>();
        for (Road r : roads) list.add(new String[] { names.get(r.a), names.get(r.b) });
        return list;
    }

    public double getRoadKm(String from, String to) {
        Integer a = indexOf.get(from);
        Integer b = indexOf.get(to);
        if (a == null || b == null) return -1;
        Road road = findRoad(a, b);
        return road == null ? -1 : road.km;
    }

    public int locationCount() { return names.size(); }

    public int roadCount() { return roads.size(); }

    // ---------- Dijkstra ----------

    public Route shortestPath(String from, String to) {
        int source = indexOrFail(from);
        int target = indexOrFail(to);
        int n = names.size();

        double[] dist = new double[n];
        int[] previous = new int[n];
        boolean[] done = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = Double.POSITIVE_INFINITY;
            previous[i] = -1;
        }
        dist[source] = 0;

        // min-heap: the closest unvisited location comes out first
        BinaryHeap<State> heap = new BinaryHeap<>((x, y) -> Double.compare(x.dist, y.dist));
        heap.insert(new State(source, 0));

        while (!heap.isEmpty()) {
            State current = heap.poll();
            int u = current.node;
            if (done[u]) continue;               // old, longer entry for this node
            done[u] = true;
            if (u == target) break;

            for (Edge edge : adjacency.get(u)) {
                if (edge.road.blocked || done[edge.to]) continue;
                double candidate = dist[u] + edge.road.km;
                if (candidate < dist[edge.to]) {  // relax the road
                    dist[edge.to] = candidate;
                    previous[edge.to] = u;
                    heap.insert(new State(edge.to, candidate));
                }
            }
        }

        if (Double.isInfinite(dist[target])) {
            return new Route(false, 0, new SinglyLinkedList<>());
        }

        // walk back from the target and put each stop at the front of the list
        SinglyLinkedList<String> path = new SinglyLinkedList<>();
        for (int at = target; at != -1; at = previous[at]) path.addFirst(names.get(at));
        return new Route(true, dist[target], path);
    }

    // ---------- internals ----------

    private int indexOrFail(String name) {
        Integer index = indexOf.get(name);
        if (index == null) throw new IllegalArgumentException("Unknown location: " + name);
        return index;
    }

    private Road findRoad(int a, int b) {
        for (Edge e : adjacency.get(a)) {
            if (e.to == b) return e.road;
        }
        return null;
    }
}
