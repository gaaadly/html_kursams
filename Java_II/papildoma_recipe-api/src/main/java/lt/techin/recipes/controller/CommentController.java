package lt.techin.recipes.controller;

import java.util.List;
import jakarta.validation.Valid;
import lt.techin.recipes.dto.CommentRequest;
import lt.techin.recipes.dto.CommentResponse;
import lt.techin.recipes.service.CommentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CommentController {
    private final CommentService service;

    public CommentController(CommentService service) {
        this.service = service;
    }

    /** Public. */
    @GetMapping("/api/recipes/{recipeId}/comments")
    public List<CommentResponse> list(Authentication authentication, @PathVariable("recipeId") Long recipeId) {
        return service.list(Callers.email(authentication), recipeId);
    }

    @PostMapping("/api/recipes/{recipeId}/comments")
    public ResponseEntity<CommentResponse> add(Authentication authentication, @PathVariable("recipeId") Long recipeId,
                                               @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.add(Callers.email(authentication), recipeId, request));
    }

    @PutMapping("/api/comments/{id}")
    public CommentResponse update(Authentication authentication, @PathVariable("id") Long id,
                                  @Valid @RequestBody CommentRequest request) {
        return service.update(Callers.email(authentication), id, request);
    }

    @DeleteMapping("/api/comments/{id}")
    public ResponseEntity<Void> delete(Authentication authentication, @PathVariable("id") Long id) {
        service.delete(Callers.email(authentication), id);
        return ResponseEntity.noContent().build();
    }
}
