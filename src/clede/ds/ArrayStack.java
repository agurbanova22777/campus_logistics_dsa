package clede.ds;

/**
 * Custom generic LIFO stack backed by a plain array that doubles when full (FR-1.2, FR-1.3).
 * push / pop / peek are O(1) (push is amortised O(1) because of the occasional resize).
 * No java.util classes are used.
 */
public class ArrayStack<T> {
    private static final int INITIAL_CAPACITY = 4;

    private Object[] data = new Object[INITIAL_CAPACITY];
    private int size = 0;

    public void push(T item) {
        // The array grows only when full, so normal pushes are constant time.
        if (size == data.length) {
            grow();
        }
        data[size++] = item;
    }

    @SuppressWarnings("unchecked")
    public T pop() {
        if (size == 0) throw new EmptyStructureException("Stack is empty");
        size--;
        T item = (T) data[size];
        data[size] = null;          // drop the reference so the object can be garbage collected
        return item;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        if (size == 0) throw new EmptyStructureException("Stack is empty");
        return (T) data[size - 1];
    }

    public boolean isEmpty() { return size == 0; }
    public int size() { return size; }

    public void clear() {
        for (int i = 0; i < size; i++) data[i] = null;
        size = 0;
    }

    private void grow() {
        Object[] bigger = new Object[data.length * 2];
        System.arraycopy(data, 0, bigger, 0, size);
        data = bigger;
    }
}
