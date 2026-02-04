package com.maksymtopor.musicai.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    private final OAuth2AuthorizedClientService authorizedClientService;

    // Update constructor to include it
    public AuthController(OAuth2AuthorizedClientService authorizedClientService) {
        this.authorizedClientService = authorizedClientService;
    }

    @GetMapping("/status")
    public Map<String, Object> getAuthStatus(@AuthenticationPrincipal OAuth2User principal) {
        Map<String, Object> response = new HashMap<>();

        if (principal != null) {
            response.put("authenticated", true);
            response.put("username", principal.getAttribute("name"));
            response.put("userId", principal.getAttribute("sub"));
            log.info("User authenticated: {}", Optional.ofNullable(principal.getAttribute("name")));
        } else {
            response.put("authenticated", false);
            log.info("User not authenticated");
        }

        return response;
    }

    @GetMapping("/success")
    public Map<String, String> loginSuccess(@AuthenticationPrincipal OAuth2User principal) {
        log.info("OAuth login successful for user: {}", Optional.ofNullable(principal.getAttribute("name")));

        Map<String, String> response = new HashMap<>();
        response.put("message", "Login successful");
        response.put("username", principal.getAttribute("name"));

        return response;
    }

    @GetMapping("/token-debug")
    public ResponseEntity<?> debugToken(
            OAuth2AuthenticationToken authentication,
            @AuthenticationPrincipal OAuth2User user) {

        if (authentication == null) {
            return ResponseEntity.ok(Map.of("error", "Not authenticated"));
        }

        log.info("Principal name: {}", authentication.getName());
        log.info("Registration ID: {}", authentication.getAuthorizedClientRegistrationId());
        log.info("User getName: {}", user.getName());

        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );

        if (authorizedClient == null) {
            return ResponseEntity.ok(Map.of(
                    "error", "No authorized client found",
                    "principalName", authentication.getName(),
                    "registrationId", authentication.getAuthorizedClientRegistrationId()
            ));
        }

        if (authorizedClient.getAccessToken() == null) {
            return ResponseEntity.ok(Map.of("error", "No access token"));
        }

        String token = authorizedClient.getAccessToken().getTokenValue();

        return ResponseEntity.ok(Map.of(
                "hasToken", true,
                "tokenLength", token.length(),
                "tokenPrefix", token.substring(0, Math.min(20, token.length())) + "...",
                "expiresAt", authorizedClient.getAccessToken().getExpiresAt(),
                "scopes", authorizedClient.getAccessToken().getScopes(),
                "principalName", authentication.getName()
        ));
    }
}