package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Package;

/** package remove <id>  (only allowed while the package is PENDING, i.e. not queued or in transit) */
public class RemovePackageCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private Package removed;

    public RemovePackageCommand(CampusContext ctx, int id) {
        this.ctx = ctx;
        this.id = id;
    }

    public String execute() throws CommandException {
        Package p = ctx.packages.get(id);
        if (p == null) throw new CommandException("Package " + id + " not found");
        if (p.getStatus() != Package.Status.PENDING) {
            throw new CommandException("Package " + id + " is " + p.getStatus() + " and cannot be removed");
        }
        removed = ctx.packages.remove(id);
        return "Removed package " + id;
    }

    public void undo() { ctx.packages.put(id, removed); }
    public String describe() { return "package remove " + id; }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
