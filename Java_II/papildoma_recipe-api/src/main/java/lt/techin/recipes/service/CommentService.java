package lt.techin.recipes.service;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import lt.techin.recipes.dto.CommentRequest;
import lt.techin.recipes.dto.CommentResponse;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.exception.ForbiddenException;
import lt.techin.recipes.exception.NotFoundException;
import lt.techin.recipes.model.Comment;
import lt.techin.recipes.model.Recipe;
import lt.techin.recipes.model.RecipeStatus;
import lt.techin.recipes.model.User;
import lt.techin.recipes.repository.CommentRepository;
import lt.techin.recipes.repository.RecipeRepository;
import lt.techin.recipes.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Comment rules: a blocked user cannot comment; only the comment's author or an ADMIN
 * may edit or delete it; comments of a HIDDEN recipe are visible to admins only.
 */
@Service
public class CommentService {
    private final CommentRepository comments;
    private final RecipeRepository recipes;
    private final UserRepository users;
    private final DtoMapper mapper;

    public CommentService(CommentRepository comments, RecipeRepository recipes, UserRepository users, DtoMapper mapper) {
        this.comments = comments;
        this.recipes = recipes;
        this.users = users;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<CommentResponse> list(String callerEmail, Long recipeId) {
        visibleRecipe(callerEmail, recipeId);
        return comments.findByRecipe_IdOrderByIdAsc(recipeId).stream().map(mapper::comment).toList();
    }

    @Transactional
    public CommentResponse add(String callerEmail, Long recipeId, CommentRequest request) {
        User me = caller(callerEmail);
        if (me.isBlocked()) {
            throw new ForbiddenException("Blocked users cannot comment");
        }
        Recipe recipe = visibleRecipe(callerEmail, recipeId);
        Comment comment = new Comment();
        comment.setText(request.text());
        comment.setRecipe(recipe);
        comment.setAuthor(me);
        comment.setCreatedAt(Instant.now());
        return mapper.comment(comments.save(comment));
    }

    @Transactional
    public CommentResponse update(String callerEmail, Long commentId, CommentRequest request) {
        Comment comment = find(commentId);
        requireAuthorOrAdmin(comment, caller(callerEmail));
        comment.setText(request.text());
        return mapper.comment(comment);
    }

    @Transactional
    public void delete(String callerEmail, Long commentId) {
        Comment comment = find(commentId);
        requireAuthorOrAdmin(comment, caller(callerEmail));
        comments.delete(comment);
    }

    private void requireAuthorOrAdmin(Comment comment, User me) {
        if (!Objects.equals(comment.getAuthor().getId(), me.getId()) && !me.isAdmin()) {
            throw new ForbiddenException("Only the author or an admin can change this comment");
        }
    }

    private Recipe visibleRecipe(String callerEmail, Long recipeId) {
        Recipe recipe = recipes.findById(recipeId).orElseThrow(() -> new NotFoundException("Recipe not found"));
        boolean admin = callerEmail != null && caller(callerEmail).isAdmin();
        if (recipe.getStatus() == RecipeStatus.HIDDEN && !admin) {
            throw new NotFoundException("Recipe not found");
        }
        return recipe;
    }

    private Comment find(Long id) {
        return comments.findById(id).orElseThrow(() -> new NotFoundException("Comment not found"));
    }

    private User caller(String email) {
        return users.findByEmail(email).orElseThrow(() -> new NotFoundException("User not found"));
    }
}
