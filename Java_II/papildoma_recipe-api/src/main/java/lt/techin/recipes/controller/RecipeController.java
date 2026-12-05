package lt.techin.recipes.controller;

import java.net.URI;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Positive;
import lt.techin.recipes.dto.PageResponse;
import lt.techin.recipes.dto.RecipeRequest;
import lt.techin.recipes.dto.RecipeResponse;
import lt.techin.recipes.dto.StatusRequest;
import lt.techin.recipes.model.RecipeStatus;
import lt.techin.recipes.query.RecipeSort;
import lt.techin.recipes.service.RecipeService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recipes")
public class RecipeController {
    private final RecipeService service;

    public RecipeController(RecipeService service) {
        this.service = service;
    }

    /**
     * GET /api/recipes?categoryId=&authorId=&q=&status=&page=0&size=10&sort=createdAt,desc   (public)
     * status is used only for admins; everyone else always sees ACTIVE recipes.
     */
    @GetMapping
    public PageResponse<RecipeResponse> search(
            Authentication authentication,
            @RequestParam(name = "status", required = false) RecipeStatus status,
            @RequestParam(name = "categoryId", required = false) @Positive Long categoryId,
            @RequestParam(name = "authorId", required = false) @Positive Long authorId,
            @RequestParam(name = "q", required = false) String q,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(name = "sort", defaultValue = "createdAt,desc") String sort) {
        Pageable pageable = PageRequest.of(page, size, RecipeSort.parse(sort));
        return service.search(Callers.email(authentication), status, categoryId, authorId, q, pageable);
    }

    /** GET /api/recipes/mine: my own recipes (login required). */
    @GetMapping("/mine")
    public PageResponse<RecipeResponse> mine(
            Authentication authentication,
            @RequestParam(name = "page", defaultValue = "0") @Min(0) int page,
            @RequestParam(name = "size", defaultValue = "10") @Min(1) @Max(100) int size,
            @RequestParam(name = "sort", defaultValue = "createdAt,desc") String sort) {
        Pageable pageable = PageRequest.of(page, size, RecipeSort.parse(sort));
        return service.mine(Callers.email(authentication), pageable);
    }

    @GetMapping("/{id}")
    public RecipeResponse get(Authentication authentication, @PathVariable("id") Long id) {
        return service.get(Callers.email(authentication), id);
    }

    @PostMapping
    public ResponseEntity<RecipeResponse> create(Authentication authentication,
                                                 @Valid @RequestBody RecipeRequest request) {
        RecipeResponse created = service.create(Callers.email(authentication), request);
        return ResponseEntity.created(URI.create("/api/recipes/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public RecipeResponse update(Authentication authentication, @PathVariable("id") Long id,
                                 @Valid @RequestBody RecipeRequest request) {
        return service.update(Callers.email(authentication), id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable("id") Long id) {
        service.delete(Callers.email(authentication), id);
        return ResponseEntity.noContent().build();
    }

    /** PATCH /api/recipes/{id}/status {"status":"HIDDEN"}   (ADMIN only) */
    @PatchMapping("/{id}/status")
    public RecipeResponse changeStatus(@PathVariable("id") Long id, @Valid @RequestBody StatusRequest request) {
        return service.changeStatus(id, request.status());
    }
}
