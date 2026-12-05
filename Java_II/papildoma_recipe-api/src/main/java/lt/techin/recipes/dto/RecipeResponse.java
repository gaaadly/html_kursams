package lt.techin.recipes.dto;

import java.time.Instant;
import lt.techin.recipes.model.RecipeStatus;

public record RecipeResponse(
        Long id,
        String title,
        String description,
        RecipeStatus status,
        CategoryResponse category,
        AuthorResponse author,
        Instant createdAt,
        Instant updatedAt) {
}
