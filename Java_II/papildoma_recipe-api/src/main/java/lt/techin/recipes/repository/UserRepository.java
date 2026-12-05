package lt.techin.recipes.repository;

import java.util.Optional;
import lt.techin.recipes.model.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);   // login and "who is calling?"
    boolean existsByEmail(String email);         // registration: unique email → 409
}
