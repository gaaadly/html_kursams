package lt.techin.recipes.service;

import java.util.List;
import lt.techin.recipes.dto.CategoryRequest;
import lt.techin.recipes.dto.CategoryResponse;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.exception.ConflictException;
import lt.techin.recipes.exception.NotFoundException;
import lt.techin.recipes.model.Category;
import lt.techin.recipes.repository.CategoryRepository;
import lt.techin.recipes.repository.RecipeRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepository categories;
    private final RecipeRepository recipes;
    private final DtoMapper mapper;

    public CategoryService(CategoryRepository categories, RecipeRepository recipes, DtoMapper mapper) {
        this.categories = categories;
        this.recipes = recipes;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> list() {
        return categories.findAll(Sort.by("name")).stream().map(mapper::category).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (categories.existsByName(request.name())) {
            throw new ConflictException("Category name already used");
        }
        Category category = new Category();
        category.setName(request.name());
        return mapper.category(categories.save(category));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = find(id);
        if (categories.existsByNameAndIdNot(request.name(), id)) {
            throw new ConflictException("Category name already used");
        }
        category.setName(request.name());
        return mapper.category(category);
    }

    /** Business rule: a category that still has recipes cannot be deleted → 409. */
    @Transactional
    public void delete(Long id) {
        Category category = find(id);
        if (recipes.existsByCategory_Id(id)) {
            throw new ConflictException("Category still has recipes");
        }
        categories.delete(category);
    }

    private Category find(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Category not found"));
    }
}
