package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Building;

public class RemoveBuildingCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private Building removed;

    public RemoveBuildingCommand(CampusContext ctx, int id) {
        this.ctx = ctx;
        this.id = id;
    }

    public String execute() throws CommandException {
        if (ctx.graph.hasRoads(id)) throw new CommandException("Remove connected roads first");
        for (clede.model.Vehicle v : ctx.vehicles.toArray()) {
            if ((v.getLocation() != null && v.getLocation() == id) ||
                    (v.routeDestination != null && v.routeDestination == id))
                throw new CommandException("Building is in use by a vehicle");
        }
        for (clede.model.EmergencyEvent e : ctx.emergencies.toArray())
            if (e.getBuildingId() != null && e.getBuildingId() == id)
                throw new CommandException("Building is in use by a waiting emergency");
        Building b = ctx.buildings.remove(id);
        if (b == null) {
            throw new CommandException("Building " + id + " not found");
        }
        removed = b;

        return "Removed building " + id;
    }

    public void undo() {
        ctx.buildings.add(removed);
    }

    public String describe() {
        return "building remove " + id;
    }

    public AuditLog.Type auditType() {
        return AuditLog.Type.ADMIN;
    }
}
