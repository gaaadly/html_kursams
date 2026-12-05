package lt.techin.recipes.service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.dto.LoginRequest;
import lt.techin.recipes.dto.RegisterRequest;
import lt.techin.recipes.dto.TokenResponse;
import lt.techin.recipes.dto.UserResponse;
import lt.techin.recipes.exception.ConflictException;
import lt.techin.recipes.exception.NotFoundException;
import lt.techin.recipes.model.User;
import lt.techin.recipes.repository.UserRepository;
import lt.techin.recipes.security.TokenService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokens;
    private final DtoMapper mapper;

    public AuthService(UserRepository users, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, TokenService tokens, DtoMapper mapper) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.tokens = tokens;
        this.mapper = mapper;
    }

    /** New account: unique email (409), password stored as a BCrypt hash, role always USER. */
    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (users.existsByEmail(request.email())) {
            throw new ConflictException("Email already used");
        }
        User user = new User();
        user.setName(request.name());
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRoles(new HashSet<>(Set.of("USER")));
        return mapper.user(users.save(user));
    }

    /** Checks email + password; a failure throws AuthenticationException (AuthController → 401). */
    public TokenResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password()));
        // Keep only ROLE_ authorities (Spring Security 7 also adds e.g. FACTOR_PASSWORD) and strip the prefix.
        List<String> roles = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .toList();
        return new TokenResponse("Bearer", tokens.issue(auth.getName(), roles), TokenService.LIFETIME_SECONDS);
    }

    /** GET /api/auth/me: the logged-in user's own data. */
    @Transactional(readOnly = true)
    public UserResponse me(String email) {
        return mapper.user(users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found")));
    }
}
