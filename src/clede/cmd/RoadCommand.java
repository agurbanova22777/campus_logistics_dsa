package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;

public class RoadCommand implements Command {
    private final CampusContext ctx;
    private final String action;
    private final int from, to, minutes;
    private int oldWeight;
    private boolean oldBlocked;
    public RoadCommand(CampusContext ctx, String action, int from, int to, int minutes) {
        this.ctx = ctx; this.action = action; this.from = from; this.to = to; this.minutes = minutes;
    }
    public String execute() throws CommandException {
        if (!ctx.buildings.contains(from) || !ctx.buildings.contains(to) || from == to)
            throw new CommandException("Road requires two different registered buildings");
        if (!action.equals("set") && !action.equals("block") && !action.equals("open") && !action.equals("remove"))
            throw new CommandException("Use road set|block|open|remove");
        // Save the previous state so the command can be undone exactly.
        oldWeight = ctx.graph.weight(from, to); oldBlocked = ctx.graph.isBlocked(from, to);
        if (!action.equals("set") && oldWeight == 0) throw new CommandException("Road does not exist");
        if (action.equals("set") && minutes <= 0) throw new CommandException("Travel time must be positive");
        ctx.graph.checkSpace(from, to);
        // Blocking keeps the old weight; removing sets the road weight to zero.
        int weight = action.equals("set") ? minutes : action.equals("remove") ? 0 : oldWeight;
        ctx.graph.set(from, to, weight, action.equals("block"));
        return "Road " + from + " <-> " + to + " " + action + "; use reroute <vehicleId> to refresh active routes";
    }
    public void undo() { ctx.graph.set(from, to, oldWeight, oldBlocked); }
    public String describe() { return "road " + action + " " + from + " " + to; }
    public AuditLog.Type auditType() { return AuditLog.Type.ROUTING; }
}
