package lt.techin.recipes.exception;

/** Logged in, but not allowed (not the author, or blocked) → 403. */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) {
        super(message);
    }
}
