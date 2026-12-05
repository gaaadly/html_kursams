package lt.techin.recipes.dto;

import java.util.List;

/** A user as the API shows it: never the password hash. */
public record UserResponse(Long id, String name, String email, List<String> roles, boolean blocked) {
}
