package clede.api;

import clede.model.EmergencyEvent;

/**
 * Contract for the emergency priority queue (FR-3.2, Nargiz Aliyeva: heap).
 * The heap must order events with EmergencyEvent.moreUrgentThan().
 * add returns false if an event with that id is already waiting.
 * poll removes and returns the most urgent event (null if empty); peek only looks at it.
 * remove(id) deletes an arbitrary event (needed to undo a "submit emergency" command).
 */
public interface EmergencyQueue {
    boolean add(EmergencyEvent event);
    EmergencyEvent poll();
    EmergencyEvent peek();
    boolean remove(int id);
    int size();
    boolean isEmpty();
    EmergencyEvent[] toArray();
}
