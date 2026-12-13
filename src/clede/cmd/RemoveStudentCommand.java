package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.Student;

public class RemoveStudentCommand implements Command {
    private final CampusContext ctx;
    private final int id;
    private Student removed;
    public RemoveStudentCommand(CampusContext ctx, int id) { this.ctx = ctx; this.id = id; }
    public String execute() throws CommandException {
        removed = ctx.students.remove(id);
        if (removed == null) throw new CommandException("Student not found");
        return "Removed student " + id;
    }
    public void undo() { ctx.students.put(id, removed); }
    public String describe() { return "student remove " + id; }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
