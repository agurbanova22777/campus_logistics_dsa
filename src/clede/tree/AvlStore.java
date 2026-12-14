package clede.tree;

import clede.api.IdStore;

/**
 * Self-balancing AVL tree keyed by entity ID.
 * After insertion or deletion, rotations keep the height difference between
 * the left and right subtrees at most one, maintaining O(log n) operations.
 */
public class AvlStore<T> implements IdStore<T> {
    private static class Node<T> {
        final int id;
        T value;
        Node<T> left;
        Node<T> right;
        int height = 1;

        Node(int id, T value) {
            this.id = id;
            this.value = value;
        }
    }

    private Node<T> root;
    private int size;
    private boolean changed;
    private T removedValue;

    public boolean put(int id, T value) {
        if (containsKey(id)) {
            return false;
        }
        // Recursive insertion is followed by height updates and rotations.
        root = insert(root, id, value);
        size++;
        return true;
    }

    public T get(int id) {
        Node<T> cur = root;
        while (cur != null) {
            if (id == cur.id) {
                return cur.value;
            }
            cur = (id < cur.id)? cur.left : cur.right;
        }
        return null;
    }

    public T remove(int id) {
        changed = false;
        removedValue = null;
        root = delete(root, id);
        if (!changed) {
            return null;
        }
        size--;
        T out = removedValue;
        removedValue = null;
        return out;
    }

    public int size() {
        return size;
    }

    public boolean containsKey(int id) {
        Node<T> cur = root;
        while (cur != null) {
            if (id == cur.id) {
                return true;
            }
            cur = (id < cur.id)? cur.left : cur.right;
        }
        return false;
    }

    private Node<T> insert(Node<T> node, int id, T value) {
        if (node == null) {
            return new Node<T> (id, value);
        }
        if (id < node.id) {
            node.left = insert(node.left, id, value);
        } else {
            node.right = insert(node.right, id, value);
        }
        return rebalance(node);
    }

    private Node<T> delete(Node<T> node, int id) {
        if (node == null) {
            return null;
        }
        if (id < node.id) {
            node.left = delete(node.left, id);
        } else if (id > node.id) {
            node.right = delete (node.right, id);
        } else {
            changed = true;
            removedValue = node.value;
            if (node.left == null) {
                return node.right;
            }
            if (node.right == null) {
                return node.left;
            }

            Node<T> succ = node.right;

            while (succ.left != null) {
                succ = succ.left;
            }

            Node<T> replacement = new Node<T> (succ.id, succ.value);
            
            replacement.left = node.left;
            replacement.right = removeMin(node.right);

            return rebalance(replacement);
        }
        return rebalance(node);
    }

    private Node<T> removeMin(Node<T> node) {
        if (node.left == null) {
            return node.right;
        }
        node.left = removeMin(node.left);
        return rebalance(node);
    }

        private int h(Node<T> node) { 
        return (node == null) ? 0:node.height; 
    }


    private void update(Node<T> node) {
        int l = h(node.left);
        int r = h(node.right);
        node.height = 1 + (l > r ? l : r);
    }

    private int balanceFactor(Node<T> node) { 
        return h(node.left) - h(node.right); 
    }

    private Node<T> rotateRight(Node<T> y) {
        Node<T> x = y.left;
        y.left = x.right;
        x.right = y;
        update(y);
        update(x);
        return x;
    }

    private Node<T> rotateLeft(Node<T> x) {
        Node<T> y = x.right;
        x.right = y.left;
        y.left = x;
        update(x);
        update(y);
        return y;
    }

    private Node<T> rebalance(Node<T> node) {
        update(node);
        int bf = balanceFactor(node);
        if (bf > 1) {
            if (balanceFactor(node.left) < 0) {
                node.left = rotateLeft(node.left);
            }
            return rotateRight(node);
        }
        if (bf < -1) {
            if (balanceFactor(node.right) > 0) {
                node.right = rotateRight(node.right);
            }
            return rotateLeft(node);
        }
        return node;
    }

    public int height() { 
        return h(root); 
    }

    public int[] keys() {
        int[] out = new int[size];
        fillKeys(root, out, new int[1]);
        return out;
    }

    private void fillKeys(Node<T> node, int[] out, int[] pos) {
        if (node == null) {
            return;
        }
        fillKeys(node.left, out, pos);
        out[pos[0]++] = node.id;
        fillKeys(node.right, out, pos);
    }

    public Object[] valuesInRange(int low, int high) {
        Object[] buffer = new Object[size];
        int[] count = new int[1];
        collect(root, low, high, buffer, count);
        Object[] out = new Object[count[0]];
        System.arraycopy(buffer, 0, out, 0, count[0]);
        return out;
    }

    private void collect(Node<T> node, int low, int high, Object[] buffer, int[] count) {
        if (node == null) {
            return;
        }
        if (low < node.id) {
            collect(node.left, low, high, buffer, count);
        }
        if (low <= node.id && node.id <= high) {
            buffer[count[0]++] = node.value;
        }
        if (high > node.id) {
            collect(node.right, low, high, buffer, count);
        }
    }

    public boolean isValidAvl() { 
        return check(root, Long.MIN_VALUE, Long.MAX_VALUE) >= 0; 
    }

    private int check(Node<T> node, long low, long high) {
        if (node == null) {
            return 0;
        }
        if (node.id <= low || node.id >= high) {
            return -1;
        }

        int l = check(node.left, low, node.id);
        int r = check(node.right, node.id, high);

        if (l < 0 || r < 0) {
            return -1;
        }
        if (l - r > 1 || r - l > 1) {
            return -1;
        }

        int real = 1 + ((l > r)? l : r);
        return (real == node.height)? real : -1;
    }
}
