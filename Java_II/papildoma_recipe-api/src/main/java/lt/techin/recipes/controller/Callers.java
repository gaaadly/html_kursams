package lt.techin.recipes.controller;

import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;

/** Who is calling? The token's "sub" (the email), or null for an anonymous visitor. */
final class Callers {
    private Callers() {
    }

    static String email(Authentication authentication) {
        if (authentication == null || authentication instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return authentication.getName();
    }
}
