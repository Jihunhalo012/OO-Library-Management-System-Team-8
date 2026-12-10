/** Thrown when an operation breaks a library rule. The message tells the user why. */
final class LibraryException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    LibraryException(String message) { super(message); }
}
