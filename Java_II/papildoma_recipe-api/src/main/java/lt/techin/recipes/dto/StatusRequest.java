package lt.techin.recipes.dto;

import jakarta.validation.constraints.NotNull;
import lt.techin.recipes.model.RecipeStatus;

/** PATCH /api/recipes/{id}/status (ADMIN): {"status":"HIDDEN"} or {"status":"ACTIVE"}. */
public record StatusRequest(@NotNull RecipeStatus status) {
}
