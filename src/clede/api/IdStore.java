package clede.api;

/**
 * Contract for the student and package trees (FR-2.1, Ikram Hasanli: BST / AVL).
 * Ikram Hasanli's tree must implement this interface (IdStore<Student> and IdStore<Package>).
 * put returns false (and changes nothing) if the id already exists.
 * get returns null if the id is absent. remove returns the removed value or null.
 */
public interface IdStore<T> {
    boolean put(int id, T value);
    T get(int id);
    T remove(int id);
    int size();
}
