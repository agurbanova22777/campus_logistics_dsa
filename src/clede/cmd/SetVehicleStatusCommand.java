package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Vehicle;

/** vehicle status <id> <AVAILABLE|BUSY|MAINTENANCE>  - a routing change that can be undone. */
public class SetVehicleStatusCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private final Vehicle.Status newStatus;
    private Vehicle vehicle;
    private Vehicle.Status oldStatus;

    public SetVehicleStatusCommand(CampusContext ctx, int id, Vehicle.Status newStatus) {
        this.ctx = ctx;
        this.id = id;
        this.newStatus = newStatus;
    }

    public String execute() throws CommandException {
        Vehicle v = ctx.vehicles.find(id);
        if (v == null) throw new CommandException("Vehicle " + id + " not found");
        if (v.getStatus() == newStatus) throw new CommandException("Vehicle " + id + " is already " + newStatus);
        vehicle = v;
        oldStatus = v.getStatus();
        v.setStatus(newStatus);
        return "Vehicle " + id + ": " + oldStatus + " -> " + newStatus;
    }

    public void undo() { vehicle.setStatus(oldStatus); }
    public String describe() { return "vehicle status " + id + " " + newStatus; }
    public AuditLog.Type auditType() { return AuditLog.Type.ROUTING; }
}
