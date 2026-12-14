package clede.ds;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Immutable, chronologically ordered audit trail built on a custom doubly linked list (FR-5.1).
 * Entries can only be appended at the tail (O(1)). There is deliberately NO remove, insert or
 * clear method, so history can never be rewritten, even by Undo.
 * Because the list is doubly linked it can be read oldest-to-newest (next pointers)
 * or newest-to-oldest (prev pointers).
 */
public class AuditLog {
    /** DISPATCH = completed dispatch, ROUTING = vehicle/route state change, ADMIN = record changes and undo/redo, ERROR = failures. */
    public enum Type { DISPATCH, ROUTING, ADMIN, ERROR }

    private static class Node {
        final AuditEntry entry;
        Node prev;
        Node next;
        Node(AuditEntry entry) { this.entry = entry; }
    }

    private static final DateTimeFormatter CLOCK = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Node head;
    private Node tail;
    private int size;

    public AuditEntry append(Type type, String message) {
        // Only append at the tail: completed history is never overwritten.
        AuditEntry entry = new AuditEntry(size + 1, CLOCK.format(LocalTime.now()), type, message);
        Node n = new Node(entry);
        if (tail == null) {
            head = n;
            tail = n;
        } else {
            n.prev = tail;
            tail.next = n;
            tail = n;
        }
        size++;
        return entry;
    }

    public int size() { return size; }

    /** 0 = oldest entry. Walks from whichever end is closer. */
    public AuditEntry get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        Node cur;
        if (index < size / 2) {
            cur = head;
            for (int i = 0; i < index; i++) cur = cur.next;
        } else {
            cur = tail;
            for (int i = size - 1; i > index; i--) cur = cur.prev;
        }
        return cur.entry;
    }

    public AuditEntry first() { return head == null ? null : head.entry; }
    public AuditEntry last() { return tail == null ? null : tail.entry; }

    /** Snapshot copy of the log: oldest first, or newest first (walked backwards through prev pointers). */
    public AuditEntry[] toArray(boolean newestFirst) {
        AuditEntry[] out = new AuditEntry[size];
        if (newestFirst) {
            Node cur = tail;
            int i = 0;
            while (cur != null) { out[i++] = cur.entry; cur = cur.prev; }
        } else {
            Node cur = head;
            int i = 0;
            while (cur != null) { out[i++] = cur.entry; cur = cur.next; }
        }
        return out;
    }

    /** How many entries of one category exist. */
    public int count(Type type) {
        int c = 0;
        for (Node cur = head; cur != null; cur = cur.next) {
            if (cur.entry.getType() == type) c++;
        }
        return c;
    }
}
