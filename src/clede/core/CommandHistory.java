package clede.core;

import clede.ds.ArrayStack;
import clede.ds.AuditLog;

/**
 * Runs commands and keeps the Undo stack and Redo stack (FR-1.2, FR-1.3).
 *  - run(): execute; on success push on the undo stack and CLEAR the redo stack (a new action
 *    makes the old "future" invalid); on failure write an ERROR entry to the audit log.
 *  - undo(): pop from the undo stack, call undo(), push on the redo stack.
 *  - redo(): pop from the redo stack, call execute() again, push on the undo stack.
 * Undoing never deletes audit entries: it appends a new ADMIN entry, so the log stays immutable.
 */
public class CommandHistory {
    private final ArrayStack<Command> undoStack = new ArrayStack<Command>();
    private final ArrayStack<Command> redoStack = new ArrayStack<Command>();
    private final AuditLog log;

    public CommandHistory(AuditLog log) { this.log = log; }

    public String run(Command command) {
        // A successful new command invalidates the old redo branch.
        try {
            String result = command.execute();
            undoStack.push(command);
            redoStack.clear();
            log.append(command.auditType(), command.describe() + " -> " + result);
            return result;
        } catch (CommandException e) {
            log.append(AuditLog.Type.ERROR, command.describe() + " failed: " + e.getMessage());
            return "ERROR: " + e.getMessage();
        }
    }

    public String undo() {
        if (undoStack.isEmpty()) {
            log.append(AuditLog.Type.ERROR, "Undo requested but there is nothing to undo");
            return "ERROR: nothing to undo";
        }
        Command c = undoStack.pop();
        c.undo();
        redoStack.push(c);
        log.append(AuditLog.Type.ADMIN, "UNDO " + c.describe());
        return "Undone: " + c.describe();
    }

    public String redo() {
        if (redoStack.isEmpty()) {
            log.append(AuditLog.Type.ERROR, "Redo requested but there is nothing to redo");
            return "ERROR: nothing to redo";
        }
        Command c = redoStack.pop();
        try {
            c.execute();
        } catch (CommandException e) {
            redoStack.push(c);
            log.append(AuditLog.Type.ERROR, "REDO " + c.describe() + " failed: " + e.getMessage());
            return "ERROR: cannot redo - " + e.getMessage();
        }
        undoStack.push(c);
        log.append(AuditLog.Type.ADMIN, "REDO " + c.describe());
        return "Redone: " + c.describe();
    }

    public int undoSize() { return undoStack.size(); }
    public int redoSize() { return redoStack.size(); }
    public String nextUndoDescription() { return undoStack.isEmpty() ? null : undoStack.peek().describe(); }
    public String nextRedoDescription() { return redoStack.isEmpty() ? null : redoStack.peek().describe(); }
}
