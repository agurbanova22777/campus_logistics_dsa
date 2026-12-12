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