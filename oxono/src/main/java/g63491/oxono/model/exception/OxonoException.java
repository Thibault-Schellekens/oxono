package g63491.oxono.model.exception;

/**
 * Custom exception class for the Oxono game.
 * Extends the RuntimeException class to provide specific error messages.
 */
public class OxonoException extends RuntimeException {
    /**
     * Constructs a new OxonoException with the specified detail message.
     *
     * @param message The detail message for the exception.
     */
    public OxonoException(String message) {
        super(message);
    }
}