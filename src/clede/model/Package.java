package clede.model;

/**
 * A campus parcel / equipment transfer (FR-2.1, FR-3.1, FR-4.2).
 * weight and volume are the two knapsack constraints, priority is the knapsack "value".
 * NOTE: the name clashes with java.lang.Package, so ALWAYS use a single-type import
 * (import clede.model.Package;) and never "import clede.model.*;".
 */
public class Package {
    /** PENDING = stored only, QUEUED = waiting in the FIFO queue, IN_TRANSIT = loaded on a van. */
    public enum Status { PENDING, QUEUED, IN_TRANSIT, DELIVERED }

    private final int id;
    private final int weight;    // kg
    private final int volume;    // litres
    private final int priority;  // 1 (low) .. 10 (high)
    private Status status = Status.PENDING;

    public Package(int id, int weight, int volume, int priority) {
        if (weight <= 0) throw new IllegalArgumentException("Weight must be positive");
        if (volume <= 0) throw new IllegalArgumentException("Volume must be positive");
        if (priority < 1 || priority > 10) throw new IllegalArgumentException("Priority must be between 1 and 10");
        this.id = id;
        this.weight = weight;
        this.volume = volume;
        this.priority = priority;
    }

    public int getId() { return id; }
    public int getWeight() { return weight; }
    public int getVolume() { return volume; }
    public int getPriority() { return priority; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    @Override
    public String toString() {
        return "Package[id=" + id + ", weight=" + weight + "kg, volume=" + volume
                + "L, priority=" + priority + ", status=" + status + "]";
    }
}
