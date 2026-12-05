package lt.techin.recipes.security;

import java.util.HashSet;
import java.util.Set;
import lt.techin.recipes.model.User;
import lt.techin.recipes.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates the first ADMIN at start-up from the environment variables ADMIN_EMAIL and ADMIN_PASSWORD.
 * Registration only creates USERs, so this is the only way to get an ADMIN. No password in code.
 */
@Component
public class AdminAccount implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwordEncoder;
    private final String email;
    private final String password;

    public AdminAccount(UserRepository users, PasswordEncoder passwordEncoder,
                        @Value("${app.admin.email:}") String email,
                        @Value("${app.admin.password:}") String password) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.email = email;
        this.password = password;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (email.isBlank() || password.isBlank() || users.existsByEmail(email)) {
            return;   // not configured, or already exists: change nothing
        }
        User admin = new User();
        admin.setName("Administrator");
        admin.setEmail(email);
        admin.setPasswordHash(passwordEncoder.encode(password));
        admin.setRoles(new HashSet<>(Set.of("ADMIN")));
        users.save(admin);
    }
}
