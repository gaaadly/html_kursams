package lt.techin.recipes.dto;

import jakarta.validation.constraints.NotBlank;

/** POST /api/auth/login. */
public record LoginRequest(@NotBlank String email, @NotBlank String password) {

    @Override
    public String toString() {
        return "LoginRequest[email=" + email + ", password=******]";
    }
}
