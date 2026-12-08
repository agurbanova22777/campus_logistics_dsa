package clede.ds;

/** Thrown when pop/dequeue/peek is attempted on an empty custom data structure. */
public class EmptyStructureException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public EmptyStructureException(String message) { super(message); }
}
