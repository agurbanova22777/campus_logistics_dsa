package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.Student;

/** student add <id> <name> */
public class AddStudentCommand implements Command {
    private final CampusContext ctx;
    private final Student student;

    public AddStudentCommand(CampusContext ctx, int id, String name) {
        this.ctx = ctx;
        this.student = new Student(id, name);
    }

    public String execute() throws CommandException {
        if (!ctx.students.put(student.getId(), student)) {
            throw new CommandException("Student " + student.getId() + " already exists");
        }
        return "Added " + student;
    }

    public void undo() { ctx.students.remove(student.getId()); }
    public String describe() { return "student add " + student.getId() + " " + student.getName(); }
    public AuditLog.Type auditType() { return AuditLog.Type.ADMIN; }
}
