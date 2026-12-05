package lt.techin.recipes.dto;

import java.util.List;
import lt.techin.recipes.model.Category;
import lt.techin.recipes.model.Comment;
import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.User;
import org.springframework.stereotype.Component;

/**
 * Entity → response DTO. Only copies fields; never calls a repository.
 * Called inside service transactions, so LAZY author/category can still be read.
 */
@Component
public class DtoMapper {

    public UserResponse user(User user) {
        List<String> roles = user.getRoles().stream().sorted().toList();
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), roles, user.isBlocked());
    }

    public AuthorResponse author(User user) {
        return new AuthorResponse(user.getId(), user.getName());
    }

    public CategoryResponse category(Category category) {
        return new CategoryResponse(category.getId(), category.getName());
    }

    public RecipeResponse recipe(Recipe recipe) {
        return new RecipeResponse(
                recipe.getId(),
                recipe.getTitle(),
                recipe.getDescription(),
                recipe.getStatus(),
                category(recipe.getCategory()),
                author(recipe.getAuthor()),
                recipe.getCreatedAt(),
                recipe.getUpdatedAt());
    }

    public CommentResponse comment(Comment comment) {
        return new CommentResponse(comment.getId(), comment.getText(), author(comment.getAuthor()), comment.getCreatedAt());
    }
}
