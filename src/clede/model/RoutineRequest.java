package clede.model;

/** One FIFO entry: a parcel, maintenance job or patrol. */
public class RoutineRequest {
    public final Package parcel;
    public final String description;
    private final int id;
    public RoutineRequest(Package parcel) {
        this.parcel = parcel; this.id = parcel.getId(); this.description = "Package " + id;
    }
    public RoutineRequest(int id, String description) {
        if (description == null || description.trim().isEmpty()) throw new IllegalArgumentException("Job description required");
        this.id = id; this.parcel = null; this.description = description;
    }
    public int getId() { return id; }
    public String toString() { return parcel == null ? "Service " + id + ": " + description : parcel.toString(); }
}
