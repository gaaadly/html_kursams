package lt.techin.recipes.controller;

import java.util.List;
import jakarta.validation.Valid;
import lt.techin.recipes.dto.BlockRequest;
import lt.techin.recipes.dto.StatsResponse;
import lt.techin.recipes.dto.UserResponse;
import lt.techin.recipes.service.AdminService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/admin is ADMIN only (SecurityConfiguration). */
@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AdminService service;

    public AdminController(AdminService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return service.users();
    }

    @PatchMapping("/users/{id}/blocked")
    public UserResponse setBlocked(@PathVariable("id") Long id, @Valid @RequestBody BlockRequest request) {
        return service.setBlocked(id, request.blocked());
    }

    @GetMapping("/stats")
    public StatsResponse stats() {
        return service.stats();
    }
}
