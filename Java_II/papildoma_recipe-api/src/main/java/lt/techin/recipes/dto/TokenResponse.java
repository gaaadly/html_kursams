package lt.techin.recipes.dto;

/** Login answer. The client sends accessToken back as  Authorization: Bearer <accessToken>. */
public record TokenResponse(String tokenType, String accessToken, long expiresInSeconds) {
}
