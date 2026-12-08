package clede.model;

/** A campus building with grid coordinates, used by the building index tree (FR-2.3). */
public class Building {
    private final int id;
    private final String name;
    private final int x;
    private final int y;

    public Building(int id, String name, int x, int y) {
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Building name must not be empty");
        this.id = id;
        this.name = name.trim();
        this.x = x;
        this.y = y;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() { return "Building[id=" + id + ", " + name + " at (" + x + "," + y + ")]"; }
}
