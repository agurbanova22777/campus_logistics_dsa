package clede.api;

import clede.model.Vehicle;

/**
 * Contract for the vehicle roster (FR-2.2, Ikram Hasanli: singly/doubly linked list).
 * add returns false if a vehicle with that id already exists.
 * findAvailable returns the first vehicle of that type whose status is AVAILABLE, or null.
 */
public interface VehicleRoster {
    boolean add(Vehicle vehicle);
    boolean insertAt(Vehicle vehicle, int index);
    Vehicle remove(int id);
    Vehicle find(int id);
    Vehicle findAvailable(Vehicle.Type type);
    int size();
    Vehicle[] toArray();
}
