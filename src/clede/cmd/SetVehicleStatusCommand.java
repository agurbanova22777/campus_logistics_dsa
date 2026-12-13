package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Vehicle;
import clede.model.Package;
import clede.model.RoutineRequest;
import clede.model.EmergencyEvent;
import clede.model.Route;

/** vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>  - a routing change that can be undone. */
public class SetVehicleStatusCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private final Vehicle.Status newStatus;
    private Vehicle vehicle;
    private Vehicle.Status oldStatus;
    private RoutineRequest oldRoutine;
    private Package[] oldPayload;
    private EmergencyEvent oldEmergency;
    private Route oldRoute;
    private Integer oldLocation, oldDestination;

    public SetVehicleStatusCommand(CampusContext ctx, int id, Vehicle.Status newStatus) {
        this.ctx = ctx;
        this.id = id;
        this.newStatus = newStatus;
    }

    public String execute() throws CommandException {
        Vehicle v = ctx.vehicles.find(id);
        if (v == null) throw new CommandException("Vehicle " + id + " not found");
        if (v.getStatus() == newStatus) throw new CommandException("Vehicle " + id + " is already " + newStatus);
        if (newStatus == Vehicle.Status.MAINTENANCE &&
                (v.activeRoutine != null || v.activeEmergency != null || v.payload.length > 0))
            throw new CommandException("Complete the active job before maintenance");
        if (newStatus == Vehicle.Status.AVAILABLE && v.routeDestination != null) {
            if (v.getLocation() == null || ctx.graph.shortest(ctx.buildings.toArray(), v.getLocation(), v.routeDestination) == null)
                throw new CommandException("Destination is unreachable; reopen a road or override the route first");
        }
        vehicle = v;
        oldStatus = v.getStatus();
        oldRoutine = v.activeRoutine; oldPayload = v.payload; oldEmergency = v.activeEmergency;
        oldRoute = v.route; oldLocation = v.getLocation(); oldDestination = v.routeDestination;
        if (newStatus == Vehicle.Status.AVAILABLE) {
            if (oldRoutine != null && oldRoutine.parcel != null) oldRoutine.parcel.setStatus(Package.Status.DELIVERED);
            for (Package p : oldPayload) p.setStatus(Package.Status.DELIVERED);
            if (v.routeDestination != null) v.setLocation(v.routeDestination);
            v.activeRoutine = null; v.payload = new Package[0]; v.activeEmergency = null;
            v.route = null; v.routeDestination = null;
        }
        v.setStatus(newStatus);
        return "Vehicle " + id + ": " + oldStatus + " -> " + newStatus;
    }

    public void undo() {
        vehicle.setStatus(oldStatus); vehicle.activeRoutine = oldRoutine; vehicle.payload = oldPayload;
        vehicle.activeEmergency = oldEmergency; vehicle.route = oldRoute; vehicle.routeDestination = oldDestination;
        vehicle.setLocation(oldLocation);
        if (newStatus == Vehicle.Status.AVAILABLE) {
            if (oldRoutine != null && oldRoutine.parcel != null) oldRoutine.parcel.setStatus(Package.Status.IN_TRANSIT);
            for (Package p : oldPayload) p.setStatus(Package.Status.IN_TRANSIT);
        }
    }
    public String describe() { return "vehicle status " + id + " " + newStatus; }
    public AuditLog.Type auditType() { return AuditLog.Type.ROUTING; }
}
