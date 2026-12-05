package lt.techin.recipes.dto;

/** GET /api/admin/stats. */
public record StatsResponse(long users, long recipes, long activeRecipes, long hiddenRecipes, long comments) {
}
