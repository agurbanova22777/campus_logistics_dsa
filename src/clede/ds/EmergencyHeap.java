package clede.ds;

import clede.api.EmergencyQueue;
import clede.model.EmergencyEvent;

/**
 * Array-based max-heap for emergency events.
 *
 * The root is always the event that should be served next.  Children are
 * stored at 2*i+1 and 2*i+2, so no Java collection or node objects are needed.
 * Duplicate-ID lookup is linear; heap repair is logarithmic.
 */
public class EmergencyHeap implements EmergencyQueue {
    private EmergencyEvent[] items = new EmergencyEvent[8];
    private int size;

    public boolean add(EmergencyEvent event) {
        if (event == null) throw new IllegalArgumentException("Event must not be null");
        for (int i = 0; i < size; i++) if (items[i].getId() == event.getId()) return false;
        if (size == items.length) {
            EmergencyEvent[] bigger = new EmergencyEvent[size * 2];
            System.arraycopy(items, 0, bigger, 0, size);
            items = bigger;
        }
        // Place the new event at the end, then move it toward the root.
        items[size] = event;
        up(size++);
        return true;
    }

    private void swap(int a, int b) {
        EmergencyEvent temp = items[a]; items[a] = items[b]; items[b] = temp;
    }

    private void up(int i) {
        while (i > 0) {
            int parent = (i - 1) / 2;
            if (!items[i].moreUrgentThan(items[parent])) break;
            swap(i, parent); i = parent;
        }
    }

    private void down(int i) {
        while (2 * i + 1 < size) {
            int child = 2 * i + 1;
            if (child + 1 < size && items[child + 1].moreUrgentThan(items[child])) child++;
            if (!items[child].moreUrgentThan(items[i])) break;
            swap(i, child); i = child;
        }
    }

    private EmergencyEvent removeAt(int i) {
        EmergencyEvent removed = items[i];
        items[i] = items[--size];
        items[size] = null;
        if (i < size) {
            if (i > 0 && items[i].moreUrgentThan(items[(i - 1) / 2])) up(i);
            else down(i);
        }
        return removed;
    }

    public EmergencyEvent peek() { return size == 0 ? null : items[0]; }
    public EmergencyEvent poll() { return size == 0 ? null : removeAt(0); }
    public boolean remove(int id) {
        for (int i = 0; i < size; i++) if (items[i].getId() == id) { removeAt(i); return true; }
        return false;
    }
    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }
    public EmergencyEvent[] toArray() {
        EmergencyEvent[] copy = new EmergencyEvent[size];
        System.arraycopy(items, 0, copy, 0, size);
        return copy;
    }
}
