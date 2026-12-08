package clede.model;

/** A delivery van, security vehicle or emergency responder (FR-2.2, FR-4.1). */
public class Vehicle {
    public enum Type { VAN, SECURITY, EMERGENCY }
    public enum Status { AVAILABLE, BUSY, MAINTENANCE }

    private final int id;
    private final String name;
    private final Type type;
    private Status status = Status.AVAILABLE;

    public Vehicle(int id, Type type, String name) {
        if (type == null) throw new IllegalArgumentException("Vehicle type must not be null");
        if (name == null || name.trim().isEmpty()) throw new IllegalArgumentException("Vehicle name must not be empty");
        this.id = id;
        this.type = type;
        this.name = name.trim();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public Type getType() { return type; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return "Vehicle[id=" + id + ", " + type + " '" + name + "', " + status + "]";
    }
}
