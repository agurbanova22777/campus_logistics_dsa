package clede.stub;

import clede.api.VehicleRoster;
import clede.model.Vehicle;

/** TEMPORARY stand-in for Person 2's vehicle linked list. Replace at integration time. */
public class ListVehicleRoster implements VehicleRoster {
    private static class Node {
        final Vehicle v;
        Node next;
        Node(Vehicle v) { this.v = v; }
    }

    private Node head;
    private int size;

    public boolean add(Vehicle vehicle) {
        if (find(vehicle.getId()) != null) return false;
        Node n = new Node(vehicle);
        n.next = head;
        head = n;
        size++;
        return true;
    }

    public Vehicle remove(int id) {
        Node prev = null;
        for (Node cur = head; cur != null; prev = cur, cur = cur.next) {
            if (cur.v.getId() == id) {
                if (prev == null) head = cur.next; else prev.next = cur.next;
                size--;
                return cur.v;
            }
        }
        return null;
    }

    public Vehicle find(int id) {
        for (Node cur = head; cur != null; cur = cur.next) if (cur.v.getId() == id) return cur.v;
        return null;
    }

    public Vehicle findAvailable(Vehicle.Type type) {
        Vehicle best = null;                       // list is newest-first, so keep the LAST match = oldest vehicle
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.v.getType() == type && cur.v.getStatus() == Vehicle.Status.AVAILABLE) best = cur.v;
        }
        return best;
    }

    public int size() { return size; }

    public Vehicle[] toArray() {
        Vehicle[] out = new Vehicle[size];
        int i = size - 1;                          // oldest first
        for (Node cur = head; cur != null; cur = cur.next) out[i--] = cur.v;
        return out;
    }
}
