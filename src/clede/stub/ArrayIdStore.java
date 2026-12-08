package clede.stub;

import clede.api.IdStore;

/** TEMPORARY stand-in for Person 2's BST. Linear search on arrays. Replace at integration time. */
public class ArrayIdStore<T> implements IdStore<T> {
    private int[] ids = new int[8];
    private Object[] values = new Object[8];
    private int size = 0;

    private int indexOf(int id) {
        for (int i = 0; i < size; i++) if (ids[i] == id) return i;
        return -1;
    }

    public boolean put(int id, T value) {
        if (indexOf(id) >= 0) return false;
        if (size == ids.length) {
            int[] ni = new int[size * 2];
            Object[] nv = new Object[size * 2];
            System.arraycopy(ids, 0, ni, 0, size);
            System.arraycopy(values, 0, nv, 0, size);
            ids = ni;
            values = nv;
        }
        ids[size] = id;
        values[size] = value;
        size++;
        return true;
    }

    @SuppressWarnings("unchecked")
    public T get(int id) {
        int i = indexOf(id);
        return i < 0 ? null : (T) values[i];
    }

    @SuppressWarnings("unchecked")
    public T remove(int id) {
        int i = indexOf(id);
        if (i < 0) return null;
        T old = (T) values[i];
        for (int j = i; j < size - 1; j++) {
            ids[j] = ids[j + 1];
            values[j] = values[j + 1];
        }
        size--;
        values[size] = null;
        return old;
    }

    public int size() { return size; }
}
