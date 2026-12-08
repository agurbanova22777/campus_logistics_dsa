package clede.cmd;

import clede.core.CampusContext;
import clede.core.Command;
import clede.core.CommandException;
import clede.ds.AuditLog;
import clede.model.EmergencyEvent;
import clede.model.Vehicle;

/**
 * dispatch  - serves the ROOT of the emergency heap, ignoring the routine queue completely
 * (emergencies always preempt routine work). Uses an EMERGENCY responder, falling back to a SECURITY vehicle.
 */
public class DispatchEmergencyCommand implements Command {
    private final CampusContext ctx;
    private EmergencyEvent event;
    private Vehicle responder;
    private Vehicle.Status responderOldStatus;

    public DispatchEmergencyCommand(CampusContext ctx) { this.ctx = ctx; }

    public String execute() throws CommandException {
        EmergencyEvent next = ctx.emergencies.peek();
        if (next == null) throw new CommandException("No emergencies are waiting");
        Vehicle r = ctx.vehicles.findAvailable(Vehicle.Type.EMERGENCY);
        if (r == null) r = ctx.vehicles.findAvailable(Vehicle.Type.SECURITY);
        if (r == null) throw new CommandException("No available responder for emergency " + next.getId());
        // all checks passed: now change state
        event = ctx.emergencies.poll();
        responder = r;
        responderOldStatus = r.getStatus();
        r.setStatus(Vehicle.Status.BUSY);
        return "Emergency " + event.getId() + " (" + event.getType() + ", urgency " + event.getUrgency()
                + ") dispatched with " + r.getName() + " (vehicle " + r.getId() + ")";
    }

    public void undo() {
        responder.setStatus(responderOldStatus);
        ctx.emergencies.add(event);        // the heap restores its own ordering
    }

    public String describe() { return "dispatch"; }
    public AuditLog.Type auditType() { return AuditLog.Type.DISPATCH; }
}
