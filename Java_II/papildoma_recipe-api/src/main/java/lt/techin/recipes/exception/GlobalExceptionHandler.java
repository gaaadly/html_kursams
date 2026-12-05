package lt.techin.recipes.exception;

import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/**
 * Global error handling: every error is the same application/problem+json body
 * {type, title, status, detail, instance, fieldErrors}. Never exception messages, SQL or class names.
 * The parent class already handles Spring's own errors (bad JSON, wrong types, 405, 415, 400 from
 * ResponseStatusException); we only shape their body.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    public record FieldError(String field, String message) {
    }

    private ProblemDetail problem(HttpStatusCode status, WebRequest request, List<FieldError> errors) {
        String detail = switch (status.value()) {
            case 400 -> "Check the request format and field constraints.";
            case 403 -> "You are not allowed to do this.";
            case 404 -> "The requested resource does not exist.";
            case 409 -> "The request conflicts with the current state of the data.";
            default -> "The request could not be processed.";
        };
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setType(URI.create("about:blank"));
        body.setTitle(HttpStatus.valueOf(status.value()).getReasonPhrase());
        body.setInstance(URI.create(((ServletWebRequest) request).getRequest().getRequestURI()));
        body.setProperty("fieldErrors", errors);
        return body;
    }

    /** Spring's own errors (400, 405, 415, ...): keep their status and headers, use our body. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode status, WebRequest request) {
        return new ResponseEntity<>(problem(status, request, List.of()), headers, status);
    }

    /** @Valid failed → 400 with one {field, message} per violation. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        List<FieldError> errors = new ArrayList<>();
        for (org.springframework.validation.FieldError violation : ex.getBindingResult().getFieldErrors()) {
            errors.add(new FieldError(violation.getField(), violation.getDefaultMessage()));
        }
        return new ResponseEntity<>(problem(status, request, errors), headers, status);
    }

    @ExceptionHandler(NotFoundException.class)
    ResponseEntity<ProblemDetail> notFound(NotFoundException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem(HttpStatus.NOT_FOUND, request, List.of()));
    }

    @ExceptionHandler(ConflictException.class)
    ResponseEntity<ProblemDetail> conflict(ConflictException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problem(HttpStatus.CONFLICT, request, List.of()));
    }

    @ExceptionHandler(ForbiddenException.class)
    ResponseEntity<ProblemDetail> forbidden(ForbiddenException ex, WebRequest request) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(problem(HttpStatus.FORBIDDEN, request, List.of()));
    }
}
