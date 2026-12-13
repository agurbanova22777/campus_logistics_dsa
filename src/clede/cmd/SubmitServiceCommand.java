package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.RoutineRequest;
import clede.model.Vehicle;

public class SubmitServiceCommand implements Command {
    private final CampusContext ctx;
    private final RoutineRequest request;
    public SubmitServiceCommand(CampusContext ctx, int id, String text) {
        this.ctx = ctx; request = new RoutineRequest(id, text);
    }
    public String execute() throws CommandException {
        for (int i = 0; i < ctx.routineQueue.size(); i++) {
            RoutineRequest r = ctx.routineQueue.get(i);
            if (r.parcel == null && r.getId() == request.getId()) throw new CommandException("Duplicate service ID");
        }
        for (Vehicle v : ctx.vehicles.toArray())
            if (v.activeRoutine != null && v.activeRoutine.parcel == null && v.activeRoutine.getId() == request.getId())
                throw new CommandException("Service is already active");
        ctx.routineQueue.enqueue(request);
        return "Queued " + request;
    }
    public void undo() { ctx.routineQueue.removeLast(); }
    public String describe() { return "service " + request.getId(); }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
