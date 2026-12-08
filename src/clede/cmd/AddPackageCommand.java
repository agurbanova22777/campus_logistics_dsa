package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Package;

/** package add <id> <weight> <volume> <priority> */
public class AddPackageCommand implements Command {
    private final CampusContext ctx;
    private final Package pkg;

    public AddPackageCommand(CampusContext ctx, int id, int weight, int volume, int priority) {
        this.ctx = ctx;
        this.pkg = new Package(id, weight, volume, priority);
    }

    public String execute() throws CommandException {
        if (!ctx.packages.put(pkg.getId(), pkg)) {
            throw new CommandException("Package " + pkg.getId() + " already exists");
        }
        return "Added " + pkg;
    }

    public void undo() { ctx.packages.remove(pkg.getId()); }
    public String describe() { return "package add " + pkg.getId(); }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
