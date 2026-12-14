package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.Route;
import clede.model.Vehicle;

/**
 * Destination override or on-demand recalculation of a vehicle route.
 * This command is the integration point between the console and Dijkstra:
 * it asks CampusGraph for a route, then stores it on the vehicle.
 */
public class RouteCommand implements Command {
    private final CampusContext ctx;
    private final int vehicleId;
    private final Integer destination;
    private Vehicle vehicle;
    private Route oldRoute;
    private Integer oldDestination;
    public RouteCommand(CampusContext ctx, int vehicleId, Integer destination) {
        this.ctx = ctx; this.vehicleId = vehicleId; this.destination = destination;
    }
    public String execute() throws CommandException {
        vehicle = ctx.vehicles.find(vehicleId);
        if (vehicle == null || vehicle.getLocation() == null) throw new CommandException("Vehicle needs a registered location");
        // A null destination means "recalculate the vehicle's current route".
        Integer target = destination == null ? vehicle.routeDestination : destination;
        if (target == null || !ctx.buildings.contains(target)) throw new CommandException("No registered route destination");
        // Dijkstra ignores blocked roads and returns null when no open route exists.
        Route route = ctx.graph.shortest(ctx.buildings.toArray(), vehicle.getLocation(), target);
        oldRoute = vehicle.route; oldDestination = vehicle.routeDestination;
        vehicle.route = route; vehicle.routeDestination = target;
        return route == null ? "UNREACHABLE: vehicle " + vehicleId + " has no open route to " + target : route.toString();
    }
    public void undo() { vehicle.route = oldRoute; vehicle.routeDestination = oldDestination; }
    public String describe() { return "route vehicle " + vehicleId; }
    public AuditLog.Type auditType() { return AuditLog.Type.ROUTING; }
}
