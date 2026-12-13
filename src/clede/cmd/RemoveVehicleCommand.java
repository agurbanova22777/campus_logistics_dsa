package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Vehicle;

/** vehicle remove <id>  (refused while the vehicle is BUSY on a job) */
public class RemoveVehicleCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private Vehicle removed;
    private int position;

    public RemoveVehicleCommand(CampusContext ctx, int id) {
        this.ctx = ctx;
        this.id = id;
    }

    public String execute() throws CommandException {
        Vehicle v = ctx.vehicles.find(id);
        if (v == null) throw new CommandException("Vehicle " + id + " not found");
        if (v.getStatus() == Vehicle.Status.BUSY) throw new CommandException("Vehicle " + id + " is BUSY and cannot be removed");
        Vehicle[] roster = ctx.vehicles.toArray();
        for (int i = 0; i < roster.length; i++) if (roster[i].getId() == id) position = i;
        removed = ctx.vehicles.remove(id);
        return "Removed vehicle " + id;
    }

    public void undo() { ctx.vehicles.insertAt(removed, position); }
    public String describe() { return "vehicle remove " + id; }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
