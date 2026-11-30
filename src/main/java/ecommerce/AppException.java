package ecommerce;

/**
 * The only application exception. Throw it with a clear message
 * (invalid input, not allowed, out of stock, DB error); menus show the message and continue.
 */
public class AppException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    /** @param message message shown to the user */
    public AppException(String message) { super(message); }

    /**
     * @param message message shown to the user
     * @param cause   underlying cause
     */
    public AppException(String message, Throwable cause) { super(message, cause); }
}
