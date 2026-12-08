package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Vehicle;

/** vehicle add <id> <VAN|SECURITY|EMERGENCY> <name> */
public class AddVehicleCommand implements Command {
    private final CampusContext ctx;
    private final Vehicle vehicle;

    public AddVehicleCommand(CampusContext ctx, int id, Vehicle.Type type, String name) {
        this.ctx = ctx;
        this.vehicle = new Vehicle(id, type, name);
    }

    public String execute() throws CommandException {
        if (!ctx.vehicles.add(vehicle)) {
            throw new CommandException("Vehicle " + vehicle.getId() + " already exists");
        }
        return "Added " + vehicle;
    }

    public void undo() { ctx.vehicles.remove(vehicle.getId()); }
    public String describe() { return "vehicle add " + vehicle.getId(); }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
