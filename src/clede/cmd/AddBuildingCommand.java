package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Building;

public class AddBuildingCommand implements Command {
    private final CampusContext ctx;
    private final Building building;

      public AddBuildingCommand(CampusContext ctx, int id, int x, int y, String name) {
        this.ctx = ctx;
        this.building = new Building(id, name, x, y);
    }

    public String execute() throws CommandException {
        if (ctx.buildings.get(building.getId()) !=null) {
            throw new CommandException("Building " + building.getId() + " exists already");
        }
        if (ctx.buildings.findAt(building.getX(), building.getY()) != null) {
            throw new CommandException("Position (" + building.getX() + "," + building.getY() + ") is not available");
        }
        ctx.buildings.add(building);
        return "Added " + building;
    }

    public void undo() { 
        ctx.buildings.remove(building.getId()); 
    }

    public String describe() { 
        return "building add " + building.getId() + " " + building.getName(); 
    }

    public AuditLog.Type auditType() { 
        return AuditLog.Type.ADMIN; 
    }
}