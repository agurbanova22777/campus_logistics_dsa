package clede.model;

public class Route {
    private final int[] buildings;
    public final long minutes;
    public Route(int[] buildings, long minutes) { this.buildings = buildings.clone(); this.minutes = minutes; }
    public int start() { return buildings[0]; }
    public int destination() { return buildings[buildings.length - 1]; }
    public int[] getBuildings() { return buildings.clone(); }
    public String toString() {
        StringBuilder s = new StringBuilder();
        for (int i = 0; i < buildings.length; i++) {
            if (i > 0) s.append(" -> ");
            s.append(buildings[i]);
        }
        return s.append(" (travel time: ").append(minutes).append(" min)").toString();
    }
}
