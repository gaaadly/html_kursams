package lt.techin.recipes.query;

import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.RecipeStatus;
import org.springframework.data.jpa.domain.Specification;

/**
 * One small database condition per filter (same idea as the course's TaskSpecifications).
 * matching(...) adds a condition ONLY for filters that were supplied; all of them combine with AND.
 */
public final class RecipeSpecifications {
    private RecipeSpecifications() {
    }

    public static Specification<Recipe> hasStatus(RecipeStatus status) {
        return (root, query, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<Recipe> inCategory(Long categoryId) {
        return (root, query, builder) -> builder.equal(root.get("category").get("id"), categoryId);
    }

    public static Specification<Recipe> byAuthor(Long authorId) {
        return (root, query, builder) -> builder.equal(root.get("author").get("id"), authorId);
    }

    /** Keyword search: title OR description contains the text, case-insensitive. */
    public static Specification<Recipe> textContains(String text) {
        String pattern = "%" + text.toLowerCase() + "%";
        return (root, query, builder) -> builder.or(
                builder.like(builder.lower(root.get("title")), pattern),
                builder.like(builder.lower(root.get("description")), pattern));
    }

    public static Specification<Recipe> matching(RecipeStatus status, Long categoryId, Long authorId, String text) {
        Specification<Recipe> spec = Specification.unrestricted();   // "no condition yet" = all rows
        if (status != null) {
            spec = spec.and(hasStatus(status));
        }
        if (categoryId != null) {
            spec = spec.and(inCategory(categoryId));
        }
        if (authorId != null) {
            spec = spec.and(byAuthor(authorId));
        }
        if (text != null && !text.isBlank()) {
            spec = spec.and(textContains(text.strip()));
        }
        return spec;
    }
}
