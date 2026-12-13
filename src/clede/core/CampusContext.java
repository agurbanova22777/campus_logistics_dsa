package clede.core;

import clede.api.EmergencyQueue;
import clede.api.IdStore;
import clede.api.VehicleRoster;
import clede.ds.AuditLog;
import clede.ds.LinkedQueue;
import clede.model.Package;
import clede.model.Student;
import clede.tree.BuildingIndex;
import clede.model.RoutineRequest;
import clede.algorithm.CampusGraph;

/**
 * Holds every shared structure of the running system. Teammates' modules are plugged in
 * through the constructor (dependency injection), so Main is the only place that chooses
 * which concrete implementation is used.
 */
public class CampusContext {
    public final IdStore<Student> students;
    public final IdStore<Package> packages;
    public final VehicleRoster vehicles;
    public final LinkedQueue<RoutineRequest> routineQueue;
    public final CampusGraph graph = new CampusGraph();
    public final EmergencyQueue emergencies;
    public final AuditLog log;
    public final CommandHistory history;
    public final BuildingIndex buildings = new BuildingIndex();
    

    public CampusContext(IdStore<Student> students, IdStore<Package> packages, VehicleRoster vehicles,
                         LinkedQueue<RoutineRequest> routineQueue, EmergencyQueue emergencies) {
        this.students = students;
        this.packages = packages;
        this.vehicles = vehicles;
        this.routineQueue = routineQueue;
        this.emergencies = emergencies;
        this.log = new AuditLog();
        this.history = new CommandHistory(log);
    }
}
