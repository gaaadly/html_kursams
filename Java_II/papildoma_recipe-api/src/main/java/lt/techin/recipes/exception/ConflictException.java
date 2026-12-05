package lt.techin.recipes.exception;

/** The request clashes with the current data (duplicate email, category still in use) → 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
