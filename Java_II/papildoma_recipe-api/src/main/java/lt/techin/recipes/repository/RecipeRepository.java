package lt.techin.recipes.repository;

import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.RecipeStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

/**
 * JpaSpecificationExecutor adds findAll(Specification, Pageable):
 * filtering (WHERE), sorting (ORDER BY) and paging (OFFSET/FETCH) all run in the database.
 */
public interface RecipeRepository extends JpaRepository<Recipe, Long>, JpaSpecificationExecutor<Recipe> {
    boolean existsByCategory_Id(Long categoryId);   // a category with recipes cannot be deleted
    long countByStatus(RecipeStatus status);         // admin statistics
}
