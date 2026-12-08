package clede.core;

import clede.ds.AuditLog;

/**
 * Command pattern: every undoable administrative action is an object with execute() and undo().
 * Rules every implementation follows:
 *  1. execute() validates first and throws CommandException without touching any state on failure.
 *  2. execute() remembers whatever it needs (old status, removed object) so undo() can reverse it exactly.
 *  3. execute() may be called again after undo() (that is how Redo works) and must give the same effect.
 */
public interface Command {
    String execute() throws CommandException;
    void undo();
    /** Short text for the audit log and the history display, e.g. "package add 7". */
    String describe();
    /** Which audit category a successful execution belongs to. */
    AuditLog.Type auditType();
}
