package clede.list;
import clede.api.VehicleRoster;
import clede.model.Vehicle;

/**
 * Custom doubly linked vehicle roster.
 * Head/tail pointers make insertion at the end constant time, while links
 * allow a vehicle node to be removed without shifting an array.
 */
public class VehicleLinkedList implements VehicleRoster {
    private static class Node {
        final Vehicle vehicle;
        Node prev;
        Node next;
        Node(Vehicle vehicle) {
            this.vehicle = vehicle;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    public boolean add(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Null is not valid for vehicle");
        }
        if (findNode(vehicle.getId()) != null) {
            return false;
        }

        Node node = new Node(vehicle);
        if (tail == null) {
            head = node;
            tail = node;
        } else {
            node.prev = tail;
            tail.next = node;
            tail = node;
        }
        size++;
        return true;
    }

     public Vehicle remove(int id) {
        Node node = findNode(id);
        if (node == null) {
            return null;
        }
        removeNode(node);
        return node.vehicle;
    }

     private void removeNode(Node node) {
        if (node.prev == null) {
            head = node.next; 
        } else {
            node.prev.next = node.next;
        }
        if (node.next == null) {
            tail = node.prev; 
        } else {
            node.next.prev = node.prev;
        }
        node.prev = null;
        node.next = null;
        size--;
    }

    public Vehicle find(int id) {
        Node node = findNode(id);
        if (node == null) {
            return null;
        } else {
            return node.vehicle;
        }
    }

    /** Restore the original roster order when undoing a removal. */
    public boolean insertAt(Vehicle vehicle, int index) {
        if (index < 0 || index > size) throw new IndexOutOfBoundsException("Roster index");
        if (index == size) return add(vehicle);
        if (findNode(vehicle.getId()) != null) return false;
        Node next = head;
        for (int i = 0; i < index; i++) next = next.next;
        Node node = new Node(vehicle);
        node.next = next; node.prev = next.prev;
        if (next.prev == null) head = node; else next.prev.next = node;
        next.prev = node; size++;
        return true;
    }

    private Node findNode(int id) {
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.vehicle.getId() == id) {
                return cur;
            }
        }
        return null;
    }

    public Vehicle findAvailable(Vehicle.Type type) {
        for (Node cur = head; cur != null; cur = cur.next) {
            Vehicle vehicle = cur.vehicle;
            if (vehicle.getType() == type && vehicle.getStatus() == Vehicle.Status.AVAILABLE) {
                return vehicle;
            }
        }
        return null;
    }

    public int size() {
        return size;
    }

    public Vehicle[] toArray() {
        return toArray(false);
    }

    public Vehicle[] toArray(boolean newestFirst) {
        Vehicle[] out = new Vehicle[size];
        int i = 0;
        if (newestFirst) {
            for (Node cur = tail; cur != null; cur = cur.prev) {
                out[i++] = cur.vehicle;
            }
        } else {
            for (Node cur = head; cur != null; cur = cur.next) {
                out[i++] = cur.vehicle;
            }
        }
        return out;
    }

    public int count(Vehicle.Type type, Vehicle.Status status) {
        int c = 0;
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.vehicle.getType() == type && cur.vehicle.getStatus() == status) {
                c++;
            }
        }
        return c;
    }
}
