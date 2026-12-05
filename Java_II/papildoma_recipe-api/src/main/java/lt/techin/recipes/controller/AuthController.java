package lt.techin.recipes.controller;

import java.net.URI;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lt.techin.recipes.dto.LoginRequest;
import lt.techin.recipes.dto.RegisterRequest;
import lt.techin.recipes.dto.TokenResponse;
import lt.techin.recipes.dto.UserResponse;
import lt.techin.recipes.service.AuthService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService service;

    public AuthController(AuthService service) {
        this.service = service;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse created = service.register(request);
        return ResponseEntity.created(URI.create("/api/auth/me")).body(created);
    }

    @PostMapping("/login")
    public TokenResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return service.me(Callers.email(authentication));
    }

    /** Wrong password or unknown email → the same 401 (the client cannot tell which emails exist). */
    @ExceptionHandler(AuthenticationException.class)
    ResponseEntity<ProblemDetail> loginFailed(HttpServletRequest request) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, "Invalid email or password.");
        body.setType(URI.create("about:blank"));
        body.setTitle(HttpStatus.UNAUTHORIZED.getReasonPhrase());
        body.setInstance(URI.create(request.getRequestURI()));
        body.setProperty("fieldErrors", List.of());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).header(HttpHeaders.WWW_AUTHENTICATE, "Bearer").body(body);
    }
}
