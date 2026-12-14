package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.*;

/** Serves the heap root, preferring emergency responders and then security vehicles. */
public class DispatchEmergencyCommand implements Command {
    private final CampusContext ctx;
    private EmergencyEvent event;
    private Vehicle responder;
    private RoutineRequest interrupted;
    private Vehicle.Status oldStatus;
    private Route oldRoute;
    private Integer oldDestination;
    public DispatchEmergencyCommand(CampusContext ctx) { this.ctx = ctx; }

    public String execute() throws CommandException {
        // Peek first: a failed dispatch must leave the emergency waiting.
        EmergencyEvent next = ctx.emergencies.peek();
        if (next == null) throw new CommandException("No emergencies are waiting");
        Vehicle best = null;
        Route bestRoute = null;
        // Priority of responders: available emergency, available security,
        // then a busy security vehicle whose routine task can be interrupted.
        for (int pass = 0; pass < 3 && best == null; pass++) {
            for (Vehicle v : ctx.vehicles.toArray()) {
                boolean eligible = pass == 0 ? v.getType() == Vehicle.Type.EMERGENCY && v.getStatus() == Vehicle.Status.AVAILABLE
                        : pass == 1 ? v.getType() == Vehicle.Type.SECURITY && v.getStatus() == Vehicle.Status.AVAILABLE
                        : v.getType() == Vehicle.Type.SECURITY && v.getStatus() == Vehicle.Status.BUSY && v.activeRoutine != null;
                if (!eligible) continue;
                Route route = null;
                if (next.getBuildingId() != null) {
                    if (v.getLocation() == null) continue;
                    route = ctx.graph.shortest(ctx.buildings.toArray(), v.getLocation(), next.getBuildingId());
                    if (route == null) continue;
                }
                if (best == null || (route != null && route.minutes < bestRoute.minutes)) { best = v; bestRoute = route; }
            }
        }
        if (best == null) throw new CommandException("No available reachable responder for emergency " + next.getId());
        responder = best; oldStatus = best.getStatus(); oldRoute = best.route; oldDestination = best.routeDestination;
        interrupted = best.activeRoutine;
        // Put interrupted routine work at the front so it resumes next.
        if (interrupted != null) ctx.routineQueue.addFirst(interrupted);
        event = ctx.emergencies.poll();
        best.activeRoutine = null; best.activeEmergency = event; best.route = bestRoute;
        best.routeDestination = event.getBuildingId(); best.setStatus(Vehicle.Status.BUSY);
        return "Emergency " + event.getId() + " dispatched with " + best.getName()
                + (interrupted == null ? "" : "; interrupted service " + interrupted.getId() + " returned to queue front")
                + (bestRoute == null ? "" : "; " + bestRoute);
    }
    public void undo() {
        if (interrupted != null) ctx.routineQueue.dequeue();
        responder.activeRoutine = interrupted; responder.activeEmergency = null;
        responder.route = oldRoute; responder.routeDestination = oldDestination; responder.setStatus(oldStatus);
        ctx.emergencies.add(event);
    }
    public String describe() { return "dispatch"; }
    public AuditLog.Type auditType() { return AuditLog.Type.DISPATCH; }
}
