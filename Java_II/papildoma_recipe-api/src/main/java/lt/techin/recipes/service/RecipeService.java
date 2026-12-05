package lt.techin.recipes.service;

import java.time.Instant;
import java.util.Objects;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.dto.PageResponse;
import lt.techin.recipes.dto.RecipeRequest;
import lt.techin.recipes.dto.RecipeResponse;
import lt.techin.recipes.exception.ForbiddenException;
import lt.techin.recipes.exception.NotFoundException;
import lt.techin.recipes.model.Category;
import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.RecipeStatus;
import lt.techin.recipes.model.User;
import lt.techin.recipes.query.RecipeSpecifications;
import lt.techin.recipes.repository.CategoryRepository;
import lt.techin.recipes.repository.CommentRepository;
import lt.techin.recipes.repository.RecipeRepository;
import lt.techin.recipes.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Recipe rules (not just CRUD):
 *  - only the author or an ADMIN may edit / delete a recipe (403 otherwise);
 *  - a blocked user cannot create recipes (403);
 *  - HIDDEN recipes are visible only to ADMINs (404 for everyone else);
 *  - only an ADMIN changes the status (URL rule in SecurityConfiguration).
 * callerEmail is the logged-in user's email, or null for an anonymous visitor.
 */
@Service
public class RecipeService {
    private final RecipeRepository recipes;
    private final CategoryRepository categories;
    private final UserRepository users;
    private final CommentRepository comments;
    private final DtoMapper mapper;

    public RecipeService(RecipeRepository recipes, CategoryRepository categories, UserRepository users,
                         CommentRepository comments, DtoMapper mapper) {
        this.recipes = recipes;
        this.categories = categories;
        this.users = users;
        this.comments = comments;
        this.mapper = mapper;
    }

    /** Filtered, sorted, paged list. Non-admins always see ACTIVE recipes only. */
    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> search(String callerEmail, RecipeStatus status, Long categoryId,
                                               Long authorId, String text, Pageable pageable) {
        RecipeStatus effectiveStatus = isAdmin(callerEmail) ? status : RecipeStatus.ACTIVE;
        Page<Recipe> page = recipes.findAll(
                RecipeSpecifications.matching(effectiveStatus, categoryId, authorId, text), pageable);
        return PageResponse.from(page.map(mapper::recipe));
    }

    /** "My recipes": everything I wrote, in every status. */
    @Transactional(readOnly = true)
    public PageResponse<RecipeResponse> mine(String callerEmail, Pageable pageable) {
        User me = caller(callerEmail);
        Page<Recipe> page = recipes.findAll(RecipeSpecifications.byAuthor(me.getId()), pageable);
        return PageResponse.from(page.map(mapper::recipe));
    }

    @Transactional(readOnly = true)
    public RecipeResponse get(String callerEmail, Long id) {
        Recipe recipe = findRecipe(id);
        if (recipe.getStatus() == RecipeStatus.HIDDEN && !isAdmin(callerEmail)) {
            throw new NotFoundException("Recipe not found");   // hidden = does not exist for non-admins
        }
        return mapper.recipe(recipe);
    }

    @Transactional
    public RecipeResponse create(String callerEmail, RecipeRequest request) {
        User me = caller(callerEmail);
        if (me.isBlocked()) {
            throw new ForbiddenException("Blocked users cannot create recipes");
        }
        Category category = findCategory(request.categoryId());

        Instant now = Instant.now();
        Recipe recipe = new Recipe();
        recipe.setTitle(request.title());
        recipe.setDescription(request.description());
        recipe.setStatus(RecipeStatus.ACTIVE);
        recipe.setCategory(category);
        recipe.setAuthor(me);                     // the author is always the caller, never from the body
        recipe.setCreatedAt(now);
        recipe.setUpdatedAt(now);
        return mapper.recipe(recipes.save(recipe));
    }

    @Transactional
    public RecipeResponse update(String callerEmail, Long id, RecipeRequest request) {
        Recipe recipe = findRecipe(id);
        User me = caller(callerEmail);
        requireAuthorOrAdmin(recipe, me);          // check BEFORE changing anything
        Category category = findCategory(request.categoryId());

        recipe.setTitle(request.title());
        recipe.setDescription(request.description());
        recipe.setCategory(category);
        recipe.setUpdatedAt(Instant.now());
        return mapper.recipe(recipe);              // managed entity: the UPDATE is written at commit
    }

    @Transactional
    public void delete(String callerEmail, Long id) {
        Recipe recipe = findRecipe(id);
        User me = caller(callerEmail);
        requireAuthorOrAdmin(recipe, me);
        comments.deleteByRecipe_Id(id);            // no cascade: remove the comments first
        recipes.delete(recipe);
    }

    /** ADMIN only (SecurityConfiguration): hide or show a recipe. */
    @Transactional
    public RecipeResponse changeStatus(Long id, RecipeStatus status) {
        Recipe recipe = findRecipe(id);
        recipe.setStatus(status);
        recipe.setUpdatedAt(Instant.now());
        return mapper.recipe(recipe);
    }

    // ---- helpers ----

    private void requireAuthorOrAdmin(Recipe recipe, User me) {
        boolean author = Objects.equals(recipe.getAuthor().getId(), me.getId());
        if (!author && !me.isAdmin()) {
            throw new ForbiddenException("Only the author or an admin can change this recipe");
        }
    }

    private boolean isAdmin(String callerEmail) {
        return callerEmail != null && caller(callerEmail).isAdmin();
    }

    private User caller(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }

    private Recipe findRecipe(Long id) {
        return recipes.findById(id).orElseThrow(() -> new NotFoundException("Recipe not found"));
    }

    private Category findCategory(Long id) {
        return categories.findById(id).orElseThrow(() -> new NotFoundException("Category not found"));
    }
}
