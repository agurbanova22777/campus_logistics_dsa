package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.EmergencyEvent;

/** emergency <id> <type> <urgency 1-5> <distance 0-999>  - joins the priority heap (FR-3.2). */
public class SubmitEmergencyCommand implements Command {
    private final CampusContext ctx;
    private final EmergencyEvent event;

    public SubmitEmergencyCommand(CampusContext ctx, int id, String type, int urgency, int distance) {
        this(ctx, id, type, urgency, distance, null);
    }

    public SubmitEmergencyCommand(CampusContext ctx, int id, String type, int urgency, int distance, Integer building) {
        this.ctx = ctx;
        this.event = new EmergencyEvent(id, type, urgency, distance, building);
    }

    public String execute() throws CommandException {
        if (event.getBuildingId() != null && !ctx.buildings.contains(event.getBuildingId()))
            throw new CommandException("Unknown emergency building");
        if (!ctx.emergencies.add(event)) {
            throw new CommandException("Emergency " + event.getId() + " already exists");
        }
        return "Emergency registered: " + event;
    }

    public void undo() { ctx.emergencies.remove(event.getId()); }
    public String describe() { return "emergency " + event.getId() + " " + event.getType(); }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
