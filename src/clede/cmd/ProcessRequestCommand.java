package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Package;
import clede.model.Vehicle;

/** process  - serves the FRONT of the routine queue with an available van. */
public class ProcessRequestCommand implements Command {
    private final CampusContext ctx;
    private Package pkg;
    private Vehicle van;

    public ProcessRequestCommand(CampusContext ctx) { this.ctx = ctx; }

    public String execute() throws CommandException {
        if (ctx.routineQueue.isEmpty()) throw new CommandException("No routine requests are waiting");
        Vehicle v = ctx.vehicles.findAvailable(Vehicle.Type.VAN);
        if (v == null) throw new CommandException("No available van for package " + ctx.routineQueue.peek().getId());
        // all checks passed: now change state
        pkg = ctx.routineQueue.dequeue();
        van = v;
        pkg.setStatus(Package.Status.IN_TRANSIT);
        van.setStatus(Vehicle.Status.BUSY);
        return "Package " + pkg.getId() + " dispatched with van " + van.getId() + " (" + van.getName() + ")";
    }

    /** Put the package back at the FRONT so FIFO order is exactly as before. */
    public void undo() {
        van.setStatus(Vehicle.Status.AVAILABLE);
        pkg.setStatus(Package.Status.QUEUED);
        ctx.routineQueue.addFirst(pkg);
    }

    public String describe() { return "process"; }
    public AuditLog.Type auditType() { return AuditLog.Type.DISPATCH; }
}
