package clede.cmd;

import clede.core.*;
import clede.ds.AuditLog;
import clede.model.Package;
import clede.model.Vehicle;
import clede.algorithm.Knapsack;

/** Batch loading uses pending parcels, leaving the FIFO queue intact. */
public class LoadVanCommand implements Command {
    private final CampusContext ctx;
    private final int vehicleId;
    private final int[] packageIds;
    private Vehicle van;
    private Package[] selected;
    public LoadVanCommand(CampusContext ctx, int vehicleId, int[] packageIds) {
        this.ctx = ctx; this.vehicleId = vehicleId; this.packageIds = packageIds.clone();
    }
    public String execute() throws CommandException {
        if (!ctx.emergencies.isEmpty()) throw new CommandException("Dispatch waiting emergencies before loading");
        van = ctx.vehicles.find(vehicleId);
        if (van == null || van.getType() != Vehicle.Type.VAN || van.getStatus() != Vehicle.Status.AVAILABLE)
            throw new CommandException("An available VAN is required");
        if (packageIds.length > 100) throw new CommandException("At most 100 candidate packages");
        Package[] candidates = new Package[packageIds.length];
        for (int i = 0; i < packageIds.length; i++) {
            for (int j = 0; j < i; j++) if (packageIds[i] == packageIds[j]) throw new CommandException("Duplicate package ID");
            candidates[i] = ctx.packages.get(packageIds[i]);
            if (candidates[i] == null || candidates[i].getStatus() != Package.Status.PENDING)
                throw new CommandException("Every candidate must be an existing PENDING package");
        }
        // Knapsack chooses the best valid combination; the FIFO queue is not changed.
        selected = Knapsack.select(candidates, van.getWeightCapacity(), van.getVolumeCapacity());
        if (selected.length == 0) throw new CommandException("No candidate package fits");
        int weight = 0, volume = 0, priority = 0;
        StringBuilder s = new StringBuilder("Loaded packages:");
        for (Package p : selected) {
            p.setStatus(Package.Status.IN_TRANSIT);
            weight += p.getWeight(); volume += p.getVolume(); priority += p.getPriority();
            s.append(' ').append(p.getId());
        }
        van.payload = selected; van.setStatus(Vehicle.Status.BUSY);
        return s.append("; weight=").append(weight).append(", volume=").append(volume).append(", priority=").append(priority).toString();
    }
    public void undo() {
        for (Package p : selected) p.setStatus(Package.Status.PENDING);
        van.payload = new Package[0]; van.setStatus(Vehicle.Status.AVAILABLE);
    }
    public String describe() { return "load " + vehicleId; }
    public AuditLog.Type auditType() { return AuditLog.Type.DISPATCH; }
}
