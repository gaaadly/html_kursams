package lt.techin.recipes.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** POST /api/auth/register. No role field: the server always gives USER. */
public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 100) String name,
        @NotBlank @Email @Size(max = 320) String email,
        @NotBlank @Size(min = 8, max = 64) String password) {

    @Override
    public String toString() {   // never print the password in logs
        return "RegisterRequest[name=" + name + ", email=" + email + ", password=******]";
    }
}
