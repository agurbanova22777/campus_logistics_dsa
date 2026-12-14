package clede.algorithm;

import clede.model.Building;
import clede.model.Route;

/**
 * Small undirected campus map implemented with an adjacency matrix.
 * Zero means no road; block flags preserve reopening weights.
 */
public class CampusGraph {
    private final int[] ids = new int[100];
    private final int[][] weights = new int[100][100];
    private final boolean[][] blocked = new boolean[100][100];
    private int size;

    private int index(int id) {
        for (int i = 0; i < size; i++) if (ids[i] == id) return i;
        return -1;
    }
    public void checkSpace(int a, int b) {
        int extra = (index(a) < 0 ? 1 : 0) + (index(b) < 0 && a != b ? 1 : 0);
        if (size + extra > ids.length) throw new IllegalArgumentException("Map limit is 100 road vertices");
    }
    private int addVertex(int id) {
        int i = index(id);
        if (i >= 0) return i;
        ids[size] = id; return size++;
    }
    public int weight(int a, int b) {
        int i = index(a), j = index(b);
        return i < 0 || j < 0 ? 0 : weights[i][j];
    }
    public boolean isBlocked(int a, int b) {
        int i = index(a), j = index(b);
        return i >= 0 && j >= 0 && blocked[i][j];
    }
    public void set(int a, int b, int minutes, boolean closed) {
        if (a == b || minutes < 0) throw new IllegalArgumentException("Road needs different endpoints and non-negative time");
        checkSpace(a, b);
        int i = addVertex(a), j = addVertex(b);
        weights[i][j] = weights[j][i] = minutes;
        blocked[i][j] = blocked[j][i] = closed;
    }
    public boolean hasRoads(int id) {
        int i = index(id);
        if (i < 0) return false;
        for (int j = 0; j < size; j++) if (weights[i][j] > 0) return true;
        return false;
    }

    /**
     * Finds the shortest open route with Dijkstra's algorithm.
     *
     * Distances start at infinity, the closest unvisited vertex is selected,
     * and its neighbours are relaxed.  The previous array is then followed
     * backwards to rebuild the route.  Complexity is O(V squared), which is
     * suitable for this small fixed-size campus map.
     */
    public Route shortest(Building[] buildings, int from, int to) {
        int n = buildings.length, start = -1, end = -1;
        for (int i = 0; i < n; i++) {
            if (buildings[i].getId() == from) start = i;
            if (buildings[i].getId() == to) end = i;
        }
        if (start < 0 || end < 0) throw new IllegalArgumentException("Unknown route building");
        long[] distance = new long[n];
        int[] previous = new int[n];
        boolean[] visited = new boolean[n];
        int[] mapIndex = new int[n];
        for (int i = 0; i < n; i++) mapIndex[i] = index(buildings[i].getId());
        for (int i = 0; i < n; i++) { distance[i] = Long.MAX_VALUE; previous[i] = -1; }
        distance[start] = 0;
        for (int step = 0; step < n; step++) {
            int u = -1;
            for (int i = 0; i < n; i++)
                if (!visited[i] && (u < 0 || distance[i] < distance[u])) u = i;
            if (u < 0 || distance[u] == Long.MAX_VALUE) break;
            visited[u] = true;
            for (int v = 0; v < n; v++) {
                int a = mapIndex[u], b = mapIndex[v];
                if (a < 0 || b < 0) continue;
                int time = weights[a][b];
                if (!visited[v] && time > 0 && !blocked[a][b] && distance[u] + time < distance[v]) {
                    distance[v] = distance[u] + time; previous[v] = u;
                }
            }
        }
        if (distance[end] == Long.MAX_VALUE) return null;
        int[] reverse = new int[n];
        int count = 0;
        for (int v = end; v != -1; v = previous[v]) reverse[count++] = buildings[v].getId();
        int[] path = new int[count];
        for (int i = 0; i < count; i++) path[i] = reverse[count - 1 - i];
        return new Route(path, distance[end]);
    }
}
