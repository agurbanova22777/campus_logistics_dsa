package clede.tree;
import clede.api.IdStore;

/**
 * Basic binary search tree keyed by the entity ID.
 * Values smaller than a node ID go left; larger values go right.
 * This is the simple tree implementation used to compare with AVL storage.
 */
public class BstStore <T> implements IdStore<T> {
    private static class Node<T> {
        final int id;
        T value;
        Node<T> left;
        Node<T> right;
        Node (int id, T value) {
            this.id = id;
            this.value = value;
        }
    }

    private Node<T> root;
    private int size;

    public boolean put(int id, T value) {
        if (root == null) {
            root = new Node<T> (id, value);
            size++;
            return true;
        }

        Node<T> cur = root;

        while (true) {
            if (id == cur.id) {
                return false;
            }
            if (id < cur.id) {
                if (cur.left == null) {
                    cur.left = new Node<T> (id, value);
                    break;
                }
                cur = cur.left;

            } else { 
                if (cur.right == null) {
                    cur.right = new Node<T> (id, value);
                    break;
                }
                cur = cur.right;
            }
        }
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
        Node<T> parent = null;
        Node<T> cur = root;
        while (cur != null && cur.id != id) {
            parent =cur;
            cur = (id < cur.id)? cur.left: cur.right;
        }
        if (cur == null) return null;
        T removed = cur.value;

        if (cur.left != null && cur.right != null) {
            Node<T> succParent = cur;
            Node<T> succ = cur.right;

            while (succ.left != null) {
                succParent = succ;
                succ = succ.left;
            }

            Node<T> replacement = new Node<T> (succ.id, succ.value);
            replacement.left = cur.left;
            replacement.right = cur.right;

            if (succParent == cur) {
                replacement.right = succ.right;
            } else {
                succParent.left = succ.right;
            }
            replaceChild(parent, cur, replacement);
        } else {
            Node<T> child = (cur.left != null)? cur.left : cur.right;
            replaceChild(parent, cur, child);
        }
        size--;
        return removed;
    }

    private void replaceChild(Node<T> parent, Node<T> old, Node<T> replacement) {
        if (parent == null) {
            root = replacement;
        } else if (parent.left == old) {
            parent.left = replacement;
        } else {
            parent.right = replacement;
        }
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

    public int height() {
        return height(root);
    }

    private int height(Node<T> node) {
        if (node == null) {
            return 0;
        }

        int left = height(node.left);
        int right = height(node.right);


        return 1 + ((left > right)? left : right);
    }


    public int[] keys() {
        int[] out = new int[size];
        fill(root, out, new int[1]);
        return out;
    }

    private void fill(Node<T> node, int[] out, int[] pos) {
        if (node == null) {
            return;
        }
        fill(node.left, out, pos);
        out[pos[0]++] = node.id;
        fill(node.right, out, pos);
    }

    public boolean isValidBst() {
        return valid(root, Long.MIN_VALUE,Long.MAX_VALUE);
    }

    private boolean valid(Node<T> node, long low, long high) {
        if (node == null) {
            return true;
        }
        if (node.id <= low || node.id >= high) return false;
        return valid(node.left, low, node.id) && valid(node.right, node.id, high);
    }
}
