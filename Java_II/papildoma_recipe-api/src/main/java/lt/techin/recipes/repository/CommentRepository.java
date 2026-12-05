package lt.techin.recipes.repository;

import java.util.List;
import lt.techin.recipes.model.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByRecipe_IdOrderByIdAsc(Long recipeId);   // comments of one recipe, oldest first
    void deleteByRecipe_Id(Long recipeId);                      // before deleting a recipe (no cascade)
}
