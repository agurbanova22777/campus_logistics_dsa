package clede.stub;

import clede.api.EmergencyQueue;
import clede.model.EmergencyEvent;

/** TEMPORARY stand-in for Person 3's heap (linear scan for the root). Replace at integration time. */
public class ArrayEmergencyQueue implements EmergencyQueue {
    private EmergencyEvent[] items = new EmergencyEvent[8];
    private int size = 0;

    private int indexOf(int id) {
        for (int i = 0; i < size; i++) if (items[i].getId() == id) return i;
        return -1;
    }

    private int bestIndex() {
        int best = -1;
        for (int i = 0; i < size; i++) {
            if (best < 0 || items[i].moreUrgentThan(items[best])) best = i;
        }
        return best;
    }

    private EmergencyEvent removeAt(int i) {
        EmergencyEvent e = items[i];
        for (int j = i; j < size - 1; j++) items[j] = items[j + 1];
        size--;
        items[size] = null;
        return e;
    }

    public boolean add(EmergencyEvent event) {
        if (indexOf(event.getId()) >= 0) return false;
        if (size == items.length) {
            EmergencyEvent[] bigger = new EmergencyEvent[size * 2];
            System.arraycopy(items, 0, bigger, 0, size);
            items = bigger;
        }
        items[size++] = event;
        return true;
    }

    public EmergencyEvent poll() { return size == 0 ? null : removeAt(bestIndex()); }
    public EmergencyEvent peek() { return size == 0 ? null : items[bestIndex()]; }

    public boolean remove(int id) {
        int i = indexOf(id);
        if (i < 0) return false;
        removeAt(i);
        return true;
    }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public EmergencyEvent[] toArray() {
        EmergencyEvent[] out = new EmergencyEvent[size];
        System.arraycopy(items, 0, out, 0, size);
        return out;
    }
}
