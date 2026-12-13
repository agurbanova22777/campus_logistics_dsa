package clede.model;

/** Minutes after midnight; one fixed driver is assumed for each vehicle. */
public class ServiceWindow {
    public final int id, start, end;
    public ServiceWindow(int id, int start, int end) {
        if (start < 0 || end > 1440 || start >= end)
            throw new IllegalArgumentException("Window must satisfy 0 <= start < end <= 1440");
        this.id = id; this.start = start; this.end = end;
    }
    public String toString() { return "Window " + id + " [" + start + ", " + end + ")"; }
}
