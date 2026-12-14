package clede.ds;

/**
 * Custom generic FIFO queue built on a doubly linked list with head and tail pointers (FR-3.1).
 * enqueue / dequeue / peek are O(1).
 * addFirst and removeLast exist so that the Undo of "process next request" and
 * "submit request" can restore the queue exactly (see ProcessRequestCommand / SubmitRequestCommand).
 */
public class LinkedQueue<T> {
    private static class Node<T> {
        final T value;
        Node<T> prev;
        Node<T> next;
        Node(T value) { this.value = value; }
    }

    private Node<T> head;   // front of the queue (next to be served)
    private Node<T> tail;   // back of the queue (most recently added)
    private int size;

    /** Add to the back. */
    public void enqueue(T item) {
        Node<T> n = new Node<T>(item);
        if (tail == null) {
            head = n;
            tail = n;
        } else {
            n.prev = tail;
            tail.next = n;
            tail = n;
        }
        size++;
    }

    /** Remove and return the front element. */
    public T dequeue() {
        // Removing the head preserves FIFO order and updates tail when empty.
        if (head == null) throw new EmptyStructureException("Queue is empty");
        Node<T> n = head;
        head = n.next;
        if (head == null) tail = null; else head.prev = null;
        size--;
        return n.value;
    }

    public T peek() {
        if (head == null) throw new EmptyStructureException("Queue is empty");
        return head.value;
    }

    /** Put an element back at the FRONT (used to undo a dequeue). */
    public void addFirst(T item) {
        Node<T> n = new Node<T>(item);
        if (head == null) {
            head = n;
            tail = n;
        } else {
            n.next = head;
            head.prev = n;
            head = n;
        }
        size++;
    }

    /** Remove and return the BACK element (used to undo an enqueue). */
    public T removeLast() {
        if (tail == null) throw new EmptyStructureException("Queue is empty");
        Node<T> n = tail;
        tail = n.prev;
        if (tail == null) head = null; else tail.next = null;
        size--;
        return n.value;
    }

    /** 0 = front of the queue. */
    public T get(int index) {
        if (index < 0 || index >= size) throw new IndexOutOfBoundsException("Index " + index + ", size " + size);
        Node<T> cur = head;
        for (int i = 0; i < index; i++) cur = cur.next;
        return cur.value;
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }
}
