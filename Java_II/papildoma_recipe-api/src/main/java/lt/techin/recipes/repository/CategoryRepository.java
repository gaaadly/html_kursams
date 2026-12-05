package lt.techin.recipes.repository;

import lt.techin.recipes.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
    boolean existsByName(String name);                     // create: name already taken?
    boolean existsByNameAndIdNot(String name, Long id);    // update: taken by ANOTHER category?
}
