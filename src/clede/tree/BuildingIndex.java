package clede.tree;
import clede.model.Building;

public class BuildingIndex {
    private static class KdNode {
        Building b;
        KdNode left;
        KdNode right;
        KdNode(Building b) {
            this.b = b;
        }
    }

    private final AvlStore <Building> byId = new AvlStore<Building>();
    private KdNode kdRoot;

    public boolean add(Building b) {
        if (b == null) {
            throw new IllegalArgumentException("Null is not valid for Buildings");
        }
        if (byId.containsKey(b.getId())) {
            return false;
        }
        if (findAt(b.getX(), b.getY()) != null) {
            return false;
        }
        byId.put(b.getId(), b);
        kdRoot = kdInsert(kdRoot, b, 0);
        
        return true;
    }

    private KdNode kdInsert(KdNode node, Building b, int depth) {
        if (node == null) {
            return new KdNode(b);
        }
        if (coord(b, depth) < coord(node.b, depth)) {
            node.left = kdInsert(node.left, b, depth + 1);
        }
        else node.right = kdInsert(node.right, b, depth + 1);
        return node;
    }

     public Building remove(int id) {
        Building b = byId.remove(id);
        if (b == null) {
            return null;
        }
        kdRoot = kdDelete(kdRoot, b, 0);
        return b;
    }

        private KdNode kdDelete(KdNode node, Building target, int depth) {
        if (node == null) {
            return null;
        }

        if (node.b.getX() == target.getX() && node.b.getY() == target.getY()) {
            if (node.right != null) {
                KdNode m = kdFindMin(node.right, depth % 2, depth + 1);
                node.b = m.b;
                node.right = kdDelete(node.right, m.b, depth + 1);
            } else if (node.left != null) {
                KdNode m = kdFindMin(node.left, depth % 2, depth + 1);
                node.b = m.b;
                node.right = kdDelete(node.left, m.b, depth + 1);
                node.left = null;
            } else {
                return null;
            }
            return node;
        }
        if (coord(target, depth) < coord(node.b, depth)) {
            node.left = kdDelete(node.left, target, depth + 1);
        }
        else {
            node.right = kdDelete(node.right, target, depth + 1);
        }
        return node;
    }

    private KdNode kdFindMin(KdNode node, int dim, int depth) {
        if (node == null) {
            return null;
        }

        if (depth % 2 == dim) {
            if (node.left == null) {
                return node;
            }
            return kdFindMin(node.left, dim, depth + 1);
        }
        KdNode best = node;
        KdNode l = kdFindMin(node.left, dim, depth + 1);
        KdNode r = kdFindMin(node.right, dim, depth + 1);

        if (l != null && coordOnAxis(l.b, dim) < coordOnAxis(best.b, dim)) {
            best = l;
        }
        if (r != null && coordOnAxis(r.b, dim) < coordOnAxis(best.b, dim)) {
            best = r;
        }
        
        return best;
    }

    public Building get(int id) { 
        return byId.get(id); 
    }

    public Building findAt(int x, int y) {
        KdNode node = kdRoot;
        int depth = 0;
        while (node != null) {
            if (node.b.getX() == x && node.b.getY() == y) return node.b;
            int value = depth % 2 == 0 ? x : y;
            node = value < coord(node.b, depth) ? node.left : node.right;
            depth++;
        }
        return null;
    }

    public boolean contains(int id) { 
        return byId.containsKey(id); 
    }

    public int size() { 
        return byId.size(); 
    }

    public Building findAt(int x, int y) {
        KdNode node = kdRoot;
        int depth = 0;
        while (node != null) {
            if (node.b.getX() == x && node.b.getY() == y) {
                return node.b;
            }
            int target = ((depth % 2) == 0)? x : y;
            node = (target < coordOnAxis(node.b, depth%2))? node.left:node.right;
            depth++;
        }
        return null;
    }

    public Building[] rangeById(int low, int high) {
        if (low > high) { 
            int t = low; 
            low = high; 
            high = t; 
        }

        Object[] raw = byId.valuesInRange(low, high);
        Building[] out = new Building[raw.length];

        for (int i = 0; i < raw.length; i++) {
            out[i] = (Building) raw[i];
        }

        return out;
    }

    public Building[] rangeByArea(int x1, int y1, int x2, int y2) {
        int minX = (x1 < x2)? x1 : x2;
        int maxX = (x1 < x2)? x2 : x1;
        int minY = (y1 < y2)? y1 : y2;
        int maxY = (y1 < y2)? y2 : y1;

        Building[] buffer = new Building[byId.size()];
        int[] count = new int[1];
        areaSearch(kdRoot, 0, minX, minY, maxX, maxY, buffer, count);
        Building[] out = new Building[count[0]];
        System.arraycopy(buffer, 0, out, 0, count[0]);
        sortById(out);

        return out;
    }

    private void areaSearch(KdNode node, int depth, int minX, int minY, int maxX, int maxY, Building[] buffer, int[] count) {
        if (node == null) {
            return;
        }
        Building b = node.b;
        if (b.getX() >= minX && b.getX() <= maxX && b.getY() >= minY && b.getY() <= maxY) {
            buffer[count[0]++] = b;
        }

        int low = (depth % 2 == 0)? minX : minY;
        int high = (depth % 2 == 0)? maxX : maxY;
        int c = coordOnAxis(b, depth % 2);
        if (low < c) areaSearch(node.left, depth + 1, minX, minY, maxX, maxY, buffer, count);
        if (high >= c) areaSearch(node.right, depth + 1, minX, minY, maxX, maxY, buffer, count);
    }

    public Building nearest(int x, int y) {
        Building[] best = new Building[1];
        double[] bestDist = new double[] { Double.POSITIVE_INFINITY };
        nearestSearch(kdRoot, 0, x, y, best, bestDist);
        return best[0];
    }

    private void nearestSearch(KdNode node, int depth, int x, int y, Building[] best, double[] bestDist) {
        if (node == null) {
            return;
        }
        long dx = (long) node.b.getX() - x;
        long dy = (long) node.b.getY() - y;
        double d = (double) dx * dx + (double) dy * dy;

        if (d < bestDist[0] || (d == bestDist[0] && node.b.getId() < best[0].getId())) {
            bestDist[0] = d;
            best[0] = node.b;
        }

        int axis = depth % 2;
        long diff = (long) (axis == 0 ? x : y) - coordOnAxis(node.b, axis);
        KdNode near = diff < 0 ? node.left : node.right;
        KdNode far = diff < 0 ? node.right : node.left;
        nearestSearch(near, depth + 1, x, y, best, bestDist);
        if ((double) diff * diff <= bestDist[0]) nearestSearch(far, depth + 1, x, y, best, bestDist);
    }

    public Building[] toArray() { 
        return rangeById(Integer.MIN_VALUE, Integer.MAX_VALUE); 
    }

    private static int coord(Building b, int depth) { 
        return coordOnAxis(b, depth % 2); 
    }

    private static int coordOnAxis(Building b, int axis) { 
        return axis == 0 ? b.getX() : b.getY(); 
    }

    private static void sortById(Building[] a) {              // insertion sort: no java.util.Arrays
        for (int i = 1; i < a.length; i++) {
            Building key = a[i];
            int j = i - 1;
            while (j >= 0 && a[j].getId() > key.getId()) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
    }

    public int idTreeHeight() { 
        return byId.height(); 
    }

    public boolean idTreeIsBalanced() { 
        return byId.isValidAvl(); 
    }
    
}
