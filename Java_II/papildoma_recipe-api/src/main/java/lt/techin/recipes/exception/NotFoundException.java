package lt.techin.recipes.exception;

/** The requested thing does not exist (or is hidden from this caller) → 404. */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) {
        super(message);
    }
}
