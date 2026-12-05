package lt.techin.recipes.dto;

import java.time.Instant;

public record CommentResponse(Long id, String text, AuthorResponse author, Instant createdAt) {
}
