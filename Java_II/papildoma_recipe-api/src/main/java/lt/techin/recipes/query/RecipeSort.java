package lt.techin.recipes.query;

import java.util.Set;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

/**
 * Turns "field,direction" into a Sort, but ONLY for allowlisted fields (never pass client text
 * straight to the query). Any other value → 400. Ties are broken by id ascending, so pages are stable.
 */
public final class RecipeSort {
    public static final Set<String> SORTABLE = Set.of("id", "title", "createdAt", "updatedAt");

    private RecipeSort() {
    }

    public static Sort parse(String sort) {
        String[] parts = sort == null ? new String[0] : sort.split(",", -1);
        if (parts.length != 2 || !SORTABLE.contains(parts[0])) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "sort must be one of " + SORTABLE + " + ,asc|desc");
        }
        Sort.Direction direction = switch (parts[1]) {
            case "asc" -> Sort.Direction.ASC;
            case "desc" -> Sort.Direction.DESC;
            default -> throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "direction must be asc or desc");
        };
        if (parts[0].equals("id")) {
            return Sort.by(direction, "id");                                   // id is unique: no tie-breaker
        }
        return Sort.by(direction, parts[0]).and(Sort.by(Sort.Direction.ASC, "id"));
    }
}
