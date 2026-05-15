package com.maksymtopor.musicai.controller;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    @GetMapping("/status")
    public AuthStatusResponse getAuthStatus(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return AuthStatusResponse.unauthenticated();
        }

        String displayName = principal.getAttribute("display_name");
        String userId = principal.getName();
        log.info("Auth status check — user: {}", displayName);

        return AuthStatusResponse.authenticated(
                displayName != null ? displayName : userId,
                userId
        );
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AuthStatusResponse(boolean authenticated, String username, String userId) {

        static AuthStatusResponse unauthenticated() {
            return new AuthStatusResponse(false, null, null);
        }

        static AuthStatusResponse authenticated(String username, String userId) {
            return new AuthStatusResponse(true, username, userId);
        }
    }
}
