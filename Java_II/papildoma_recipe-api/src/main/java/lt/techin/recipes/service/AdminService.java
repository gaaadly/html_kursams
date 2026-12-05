package lt.techin.recipes.service;

import java.util.List;
import lt.techin.recipes.dto.DtoMapper;
import lt.techin.recipes.dto.StatsResponse;
import lt.techin.recipes.dto.UserResponse;
import lt.techin.recipes.exception.ConflictException;
import lt.techin.recipes.exception.NotFoundException;
import lt.techin.recipes.model.RecipeStatus;
import lt.techin.recipes.model.User;
import lt.techin.recipes.repository.CommentRepository;
import lt.techin.recipes.repository.RecipeRepository;
import lt.techin.recipes.repository.UserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** ADMIN actions on users and statistics (the URL rule /api/admin/** allows ADMIN only). */
@Service
public class AdminService {
    private final UserRepository users;
    private final RecipeRepository recipes;
    private final CommentRepository comments;
    private final DtoMapper mapper;

    public AdminService(UserRepository users, RecipeRepository recipes, CommentRepository comments, DtoMapper mapper) {
        this.users = users;
        this.recipes = recipes;
        this.comments = comments;
        this.mapper = mapper;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> users() {
        return users.findAll(Sort.by("id")).stream().map(mapper::user).toList();
    }

    /** Block or unblock a user. An ADMIN cannot be blocked (409), so the system always keeps an admin. */
    @Transactional
    public UserResponse setBlocked(Long id, boolean blocked) {
        User user = users.findById(id).orElseThrow(() -> new NotFoundException("User not found"));
        if (blocked && user.isAdmin()) {
            throw new ConflictException("Admins cannot be blocked");
        }
        user.setBlocked(blocked);
        return mapper.user(user);
    }

    @Transactional(readOnly = true)
    public StatsResponse stats() {
        return new StatsResponse(users.count(), recipes.count(),
                recipes.countByStatus(RecipeStatus.ACTIVE), recipes.countByStatus(RecipeStatus.HIDDEN),
                comments.count());
    }
}
