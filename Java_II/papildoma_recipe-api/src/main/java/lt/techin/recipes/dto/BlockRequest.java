package lt.techin.recipes.dto;

import jakarta.validation.constraints.NotNull;

/** PATCH /api/admin/users/{id}/blocked (ADMIN): {"blocked":true} or {"blocked":false}. */
public record BlockRequest(@NotNull Boolean blocked) {
}
