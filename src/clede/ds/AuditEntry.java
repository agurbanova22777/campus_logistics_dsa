package clede.ds;

/** One immutable line of the audit trail. All fields are final and there are no setters. */
public final class AuditEntry {
    private final int sequence;
    private final String time;
    private final AuditLog.Type type;
    private final String message;

    AuditEntry(int sequence, String time, AuditLog.Type type, String message) {
        this.sequence = sequence;
        this.time = time;
        this.type = type;
        this.message = message;
    }

    public int getSequence() { return sequence; }
    public String getTime() { return time; }
    public AuditLog.Type getType() { return type; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return "#" + sequence + " [" + time + "] " + type + " - " + message;
    }
}
