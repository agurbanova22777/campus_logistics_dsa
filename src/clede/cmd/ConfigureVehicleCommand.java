package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.Vehicle;
import clede.model.Route;

public class ConfigureVehicleCommand implements Command {
    private final CampusContext ctx;
    private final int id, first, second;
    private final boolean location;
    private Vehicle vehicle;
    private Integer oldLocation;
    private int oldWeight, oldVolume;
    private Route oldRoute;
    public ConfigureVehicleCommand(CampusContext ctx, int id, int first, int second, boolean location) {
        this.ctx = ctx; this.id = id; this.first = first; this.second = second; this.location = location;
    }
    public String execute() throws CommandException {
        vehicle = ctx.vehicles.find(id);
        if (vehicle == null) throw new CommandException("Unknown vehicle");
        if (location && !ctx.buildings.contains(first)) throw new CommandException("Unknown building");
        if (!location && (vehicle.getStatus() == Vehicle.Status.BUSY || first < 1 || first > 200 || second < 1 || second > 200))
            throw new CommandException("Capacity change requires an idle vehicle and capacities 1..200");
        oldLocation = vehicle.getLocation(); oldWeight = vehicle.getWeightCapacity(); oldVolume = vehicle.getVolumeCapacity(); oldRoute = vehicle.route;
        if (location) { vehicle.setLocation(first); vehicle.route = null; }
        else vehicle.setCapacity(first, second);
        return vehicle.toString();
    }
    public void undo() {
        vehicle.setLocation(oldLocation); vehicle.setCapacity(oldWeight, oldVolume); vehicle.route = oldRoute;
    }
    public String describe() { return "vehicle " + (location ? "location " : "capacity ") + id; }
    public AuditLog.Type auditType() { return AuditLog.Type.ROUTING; }
}
