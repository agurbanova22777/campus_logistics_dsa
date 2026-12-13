package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Package;
import clede.model.RoutineRequest;

/** request <packageId>  - puts a PENDING package at the back of the routine FIFO queue (FR-3.1). */
public class SubmitRequestCommand implements Command {
    private final CampusContext ctx;
    private final int packageId;
    private Package pkg;

    public SubmitRequestCommand(CampusContext ctx, int packageId) {
        this.ctx = ctx;
        this.packageId = packageId;
    }

    public String execute() throws CommandException {
        Package p = ctx.packages.get(packageId);
        if (p == null) throw new CommandException("Package " + packageId + " not found");
        if (p.getStatus() != Package.Status.PENDING) {
            throw new CommandException("Package " + packageId + " is already " + p.getStatus());
        }
        pkg = p;
        ctx.routineQueue.enqueue(new RoutineRequest(pkg));
        pkg.setStatus(Package.Status.QUEUED);
        return "Package " + packageId + " queued (position " + ctx.routineQueue.size() + ")";
    }

    /** Undo runs in strict reverse order, so this package is guaranteed to be the last in the queue. */
    public void undo() {
        ctx.routineQueue.removeLast();
        pkg.setStatus(Package.Status.PENDING);
    }

    public String describe() { return "request " + packageId; }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
