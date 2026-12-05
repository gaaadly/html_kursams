package lt.techin.recipes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

/** Create and update body. No author, status or id: those are decided by the server. */
public record RecipeRequest(
        @NotBlank @Size(min = 3, max = 100) String title,
        @NotBlank @Size(max = 2000) String description,
        @NotNull @Positive Long categoryId) {
}
