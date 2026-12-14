package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.ServiceWindow;
import clede.model.Vehicle;
import clede.algorithm.IntervalScheduler;

/** A non-null window adds a candidate; null assigns the greedy schedule. */
public class ScheduleCommand implements Command {
    private final CampusContext ctx;
    private final int vehicleId;
    private final ServiceWindow window;
    private Vehicle vehicle;
    private ServiceWindow[] oldWindows, oldSchedule;
    public ScheduleCommand(CampusContext ctx, int vehicleId, ServiceWindow window) {
        this.ctx = ctx; this.vehicleId = vehicleId; this.window = window;
    }
    public String execute() throws CommandException {
        vehicle = ctx.vehicles.find(vehicleId);
        if (vehicle == null) throw new CommandException("Unknown vehicle");
        if (window != null) for (ServiceWindow w : vehicle.windows)
            if (w.id == window.id) throw new CommandException("Duplicate window ID for this vehicle");
        oldWindows = vehicle.windows; oldSchedule = vehicle.schedule;
        if (window != null) {
            vehicle.windows = new ServiceWindow[oldWindows.length + 1];
            System.arraycopy(oldWindows, 0, vehicle.windows, 0, oldWindows.length);
            vehicle.windows[oldWindows.length] = window;
            return "Added " + window + " for vehicle " + vehicleId;
        }
        // A null window means that all collected candidates should be scheduled.
        vehicle.schedule = IntervalScheduler.select(vehicle.windows);
        StringBuilder s = new StringBuilder("Assigned " + vehicle.schedule.length + " windows to vehicle " + vehicleId + " and its driver");
        for (ServiceWindow w : vehicle.schedule) s.append("\n  ").append(w);
        return s.toString();
    }
    public void undo() { vehicle.windows = oldWindows; vehicle.schedule = oldSchedule; }
    public String describe() { return (window == null ? "schedule " : "window add ") + vehicleId; }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
