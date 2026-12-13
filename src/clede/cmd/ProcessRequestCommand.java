package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.Package;
import clede.model.RoutineRequest;
import clede.model.Vehicle;

/** Processes the front request, preserving FIFO across parcels and service jobs. */
public class ProcessRequestCommand implements Command {
    private final CampusContext ctx;
    private RoutineRequest request;
    private Vehicle vehicle;
    public ProcessRequestCommand(CampusContext ctx) { this.ctx = ctx; }
    public String execute() throws CommandException {
        if (!ctx.emergencies.isEmpty()) throw new CommandException("Dispatch waiting emergencies before routine work");
        if (ctx.routineQueue.isEmpty()) throw new CommandException("No routine requests are waiting");
        RoutineRequest next = ctx.routineQueue.peek();
        Vehicle.Type type = next.parcel == null ? Vehicle.Type.SECURITY : Vehicle.Type.VAN;
        Vehicle chosen = null;
        for (Vehicle v : ctx.vehicles.toArray()) {
            if (v.getType() == type && v.getStatus() == Vehicle.Status.AVAILABLE &&
                    (next.parcel == null || (next.parcel.getWeight() <= v.getWeightCapacity() &&
                    next.parcel.getVolume() <= v.getVolumeCapacity()))) { chosen = v; break; }
        }
        if (chosen == null) throw new CommandException("No available suitable " + type + " for front request");
        request = ctx.routineQueue.dequeue(); vehicle = chosen;
        vehicle.activeRoutine = request; vehicle.setStatus(Vehicle.Status.BUSY);
        if (request.parcel != null) request.parcel.setStatus(Package.Status.IN_TRANSIT);
        return request.description + " dispatched with " + vehicle.getName() + " (vehicle " + vehicle.getId() + ")";
    }
    public void undo() {
        vehicle.setStatus(Vehicle.Status.AVAILABLE); vehicle.activeRoutine = null;
        if (request.parcel != null) request.parcel.setStatus(Package.Status.QUEUED);
        ctx.routineQueue.addFirst(request);
    }
    public String describe() { return "process"; }
    public AuditLog.Type auditType() { return AuditLog.Type.DISPATCH; }
}
