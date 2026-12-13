package clede.model;

/**
 * An emergency call (FR-3.2).
 * Agreed composite score (higher = more urgent):  score = urgency * 1000 - distance
 * so urgency always dominates and distance only breaks ties between equal urgency levels.
 * Remaining ties are broken by the lower id (deterministic tie-break).
 */
public class EmergencyEvent {
    private final int id;
    private final String type;     // e.g. MEDICAL, FIRE
    private final int urgency;     // 1 (minor) .. 5 (life threatening)
    private final int distance;    // 0 .. 999 (metres from the nearest responder / travel time)
    private final Integer buildingId;

    public EmergencyEvent(int id, String type, int urgency, int distance) {
        this(id, type, urgency, distance, null);
    }

    public EmergencyEvent(int id, String type, int urgency, int distance, Integer buildingId) {
        if (type == null || type.trim().isEmpty()) throw new IllegalArgumentException("Emergency type must not be empty");
        if (urgency < 1 || urgency > 5) throw new IllegalArgumentException("Urgency must be between 1 and 5");
        if (distance < 0 || distance > 999) throw new IllegalArgumentException("Distance must be between 0 and 999");
        this.id = id;
        this.type = type.trim().toUpperCase();
        this.urgency = urgency;
        this.distance = distance;
        this.buildingId = buildingId;
    }

    public int getId() { return id; }
    public String getType() { return type; }
    public int getUrgency() { return urgency; }
    public int getDistance() { return distance; }
    public Integer getBuildingId() { return buildingId; }

    /** Composite priority score, higher means serve first. */
    public int score() { return urgency * 1000 - distance; }

    /** The ordering rule the heap must use. Returns true if this event must be served before other. */
    public boolean moreUrgentThan(EmergencyEvent other) {
        if (score() != other.score()) return score() > other.score();
        return id < other.id;
    }

    @Override
    public String toString() {
        return "Emergency[id=" + id + ", " + type + ", urgency=" + urgency + ", distance=" + distance
                + ", score=" + score() + "]";
    }
}
