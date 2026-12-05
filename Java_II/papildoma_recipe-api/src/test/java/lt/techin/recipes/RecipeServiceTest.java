package lt.techin.recipes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.dto.RecipeRequest;
import lt.techin.recipes.dto.RecipeResponse;
import lt.techin.recipes.exception.ForbiddenException;
import lt.techin.recipes.model.Category;
import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.User;
import lt.techin.recipes.repository.CategoryRepository;
import lt.techin.recipes.repository.CommentRepository;
import lt.techin.recipes.repository.RecipeRepository;
import lt.techin.recipes.repository.UserRepository;
import lt.techin.recipes.service.RecipeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Service-layer test with MOCKS: no Spring, no database. The repositories are fakes whose answers
 * we define with when(...).thenReturn(...), so we test only the business rules of RecipeService.
 */
@ExtendWith(MockitoExtension.class)
class RecipeServiceTest {
    @Mock RecipeRepository recipes;
    @Mock CategoryRepository categories;
    @Mock UserRepository users;
    @Mock CommentRepository comments;

    RecipeService service;

    @BeforeEach
    void setUp() {
        service = new RecipeService(recipes, categories, users, comments, new DtoMapper());
    }

    @Test
    void anotherUserCannotEditARecipe() {
        User alice = user(1L, "alice@test.lt", "USER");
        User bob = user(2L, "bob@test.lt", "USER");
        Recipe recipe = recipe(10L, alice, category(5L));
        when(recipes.findById(10L)).thenReturn(Optional.of(recipe));
        when(users.findByEmail("bob@test.lt")).thenReturn(Optional.of(bob));

        assertThrows(ForbiddenException.class,
                () -> service.update("bob@test.lt", 10L, new RecipeRequest("Changed", "Text", 5L)));
        assertEquals("Soup", recipe.getTitle());   // nothing was changed
    }

    @Test
    void theAuthorCanEditTheirRecipe() {
        User alice = user(1L, "alice@test.lt", "USER");
        Category soups = category(5L);
        Recipe recipe = recipe(10L, alice, soups);
        when(recipes.findById(10L)).thenReturn(Optional.of(recipe));
        when(users.findByEmail("alice@test.lt")).thenReturn(Optional.of(alice));
        when(categories.findById(5L)).thenReturn(Optional.of(soups));

        RecipeResponse response = service.update("alice@test.lt", 10L, new RecipeRequest("Better soup", "Text", 5L));

        assertEquals("Better soup", response.title());
    }

    @Test
    void anAdminCanDeleteSomeoneElsesRecipe() {
        User alice = user(1L, "alice@test.lt", "USER");
        User admin = user(9L, "admin@test.lt", "ADMIN");
        Recipe recipe = recipe(10L, alice, category(5L));
        when(recipes.findById(10L)).thenReturn(Optional.of(recipe));
        when(users.findByEmail("admin@test.lt")).thenReturn(Optional.of(admin));

        service.delete("admin@test.lt", 10L);

        verify(comments).deleteByRecipe_Id(10L);
        verify(recipes).delete(recipe);
    }

    @Test
    void aBlockedUserCannotCreateRecipes() {
        User blocked = user(3L, "blocked@test.lt", "USER");
        blocked.setBlocked(true);
        when(users.findByEmail("blocked@test.lt")).thenReturn(Optional.of(blocked));

        assertThrows(ForbiddenException.class,
                () -> service.create("blocked@test.lt", new RecipeRequest("Soup", "Text", 5L)));
        verify(recipes, never()).save(any());   // nothing stored
    }

    // ---- small builders ----

    private static User user(Long id, String email, String role) {
        User user = new User();
        user.setId(id);
        user.setName("Name " + id);
        user.setEmail(email);
        user.setRoles(new HashSet<>(Set.of(role)));
        return user;
    }

    private static Category category(Long id) {
        Category category = new Category();
        category.setId(id);
        category.setName("Soups");
        return category;
    }

    private static Recipe recipe(Long id, User author, Category category) {
        Recipe recipe = new Recipe();
        recipe.setId(id);
        recipe.setTitle("Soup");
        recipe.setDescription("Text");
        recipe.setAuthor(author);
        recipe.setCategory(category);
        recipe.setCreatedAt(Instant.now());
        recipe.setUpdatedAt(Instant.now());
        return recipe;
    }
}
