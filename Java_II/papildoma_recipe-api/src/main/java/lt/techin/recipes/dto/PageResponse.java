package lt.techin.recipes.dto;

import java.util.List;
import org.springframework.data.domain.Page;

/** Our own five-field page envelope (never Spring's Page JSON, which is an internal detail). */
public record PageResponse<T>(List<T> content, int number, int size, long totalElements, int totalPages) {

    public static <T> PageResponse<T> from(Page<T> page) {
        return new PageResponse<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}
