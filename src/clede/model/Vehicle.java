package clede.model;

/** A delivery van, security vehicle or emergency responder (FR-2.2, FR-4.1). */
public class Vehicle {
    public enum Type { VAN, SECURITY, EMERGENCY }
    public enum Status { AVAILABLE, BUSY, MAINTENANCE }

    private final int id;
    private final String name;
    private final Type type;
    private Status status = Status.AVAILABLE;
    private Integer location;
    private int weightCapacity = 100, volumeCapacity = 100;
    public RoutineRequest activeRoutine;
    public Package[] payload = new Package[0];
    public EmergencyEvent activeEmergency;
    public Route route;
    public Integer routeDestination;
    public ServiceWindow[] windows = new ServiceWindow[0];
    public ServiceWindow[] schedule = new ServiceWindow[0];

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
    public Integer getLocation() { return location; }
    public void setLocation(Integer location) { this.location = location; }
    public int getWeightCapacity() { return weightCapacity; }
    public int getVolumeCapacity() { return volumeCapacity; }
    public void setCapacity(int weight, int volume) {
        if (weight < 1 || weight > 200 || volume < 1 || volume > 200)
            throw new IllegalArgumentException("Capacities must be 1..200");
        weightCapacity = weight; volumeCapacity = volume;
    }

    @Override
    public String toString() {
        return "Vehicle[id=" + id + ", " + type + " '" + name + "', " + status
                + ", location=" + location + ", capacity=" + weightCapacity + "kg/" + volumeCapacity
                + "L, route=" + (route == null ? "none/unreachable" : route) + "]";
    }
}
