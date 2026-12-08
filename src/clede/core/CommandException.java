package clede.core;

/** A command could not be carried out. Commands must throw it BEFORE changing any state. */
public class CommandException extends Exception {
    private static final long serialVersionUID = 1L;
    public CommandException(String message) { super(message); }
}
