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

/**
 * REST controller for OAuth 2.0 authentication operations with Google/YouTube.
 *
 * <p>This controller provides endpoints for:
 * <ul>
 *   <li>Checking user authentication status</li>
 *   <li>Handling successful OAuth login callbacks</li>
 *   <li>Debugging OAuth tokens (development only)</li>
 * </ul>
 *
 * <p>Authentication is handled via Spring Security's OAuth2 client implementation.
 * Access tokens are managed through {@link OAuth2AuthorizedClientService} and are
 * used for YouTube Data API operations.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    // Response field names
    private static final String FIELD_AUTHENTICATED = "authenticated";
    private static final String FIELD_USERNAME = "username";
    private static final String FIELD_USER_ID = "userId";
    private static final String FIELD_MESSAGE = "message";
    private static final String FIELD_ERROR = "error";
    private static final String FIELD_HAS_TOKEN = "hasToken";
    private static final String FIELD_TOKEN_LENGTH = "tokenLength";
    private static final String FIELD_TOKEN_PREFIX = "tokenPrefix";
    private static final String FIELD_EXPIRES_AT = "expiresAt";
    private static final String FIELD_SCOPES = "scopes";
    private static final String FIELD_PRINCIPAL_NAME = "principalName";
    private static final String FIELD_REGISTRATION_ID = "registrationId";

    // OAuth2 attribute names
    private static final String OAUTH_ATTR_NAME = "name";
    private static final String OAUTH_ATTR_SUB = "sub";

    // Messages
    private static final String MSG_LOGIN_SUCCESS = "Login successful";
    private static final String MSG_NOT_AUTHENTICATED = "Not authenticated";
    private static final String MSG_NO_CLIENT = "No authorized client found";
    private static final String MSG_NO_TOKEN = "No access token";
    private static final String MSG_UNKNOWN = "Unknown";

    // Token display
    private static final int TOKEN_PREFIX_LENGTH = 20;
    private static final String TOKEN_SUFFIX = "...";

    private final OAuth2AuthorizedClientService authorizedClientService;

    /**
     * Constructs an AuthController with required OAuth2 services.
     *
     * @param authorizedClientService service for managing OAuth2 authorized clients
     * @throws IllegalArgumentException if authorizedClientService is null
     */
    public AuthController(OAuth2AuthorizedClientService authorizedClientService) {
        if (authorizedClientService == null) {
            throw new IllegalArgumentException("OAuth2AuthorizedClientService cannot be null");
        }
        this.authorizedClientService = authorizedClientService;
    }

    /**
     * Retrieves the current authentication status of the user.
     *
     * <p>This endpoint can be called without authentication to check if a user
     * is currently logged in. If authenticated, returns user details from the
     * OAuth2 principal.
     *
     * @param principal the authenticated OAuth2 user, or {@code null} if not authenticated
     * @return a map containing authentication status and user details if authenticated
     *         <ul>
     *           <li>{@code authenticated}: boolean indicating login status</li>
     *           <li>{@code username}: user's display name (only if authenticated)</li>
     *           <li>{@code userId}: user's unique OAuth2 subject ID (only if authenticated)</li>
     *         </ul>
     */
    @GetMapping("/status")
    public Map<String, Object> getAuthStatus(@AuthenticationPrincipal OAuth2User principal) {
        Map<String, Object> response = new HashMap<>();

        if (principal != null) {
            // Safely extract attributes with null checks
            String username = principal.getAttribute(OAUTH_ATTR_NAME);
            String userId = principal.getAttribute(OAUTH_ATTR_SUB);

            response.put(FIELD_AUTHENTICATED, true);
            response.put(FIELD_USERNAME, username != null ? username : MSG_UNKNOWN);
            response.put(FIELD_USER_ID, userId != null ? userId : MSG_UNKNOWN);

            log.info("User authenticated: {}", username);
        } else {
            response.put(FIELD_AUTHENTICATED, false);
            log.info("User not authenticated");
        }

        return response;
    }

    /**
     * Handles successful OAuth 2.0 login callback.
     *
     * <p>This endpoint is called after successful Google OAuth authentication.
     * It confirms the login and returns basic user information.
     *
     * @param principal the authenticated OAuth2 user (guaranteed non-null by Spring Security)
     * @return a map containing success message and username
     * @throws IllegalStateException if principal is unexpectedly null
     */
    @GetMapping("/success")
    public Map<String, String> loginSuccess(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            log.error("Login success endpoint called with null principal");
            throw new IllegalStateException("Authentication principal cannot be null");
        }

        String username = principal.getAttribute(OAUTH_ATTR_NAME);
        log.info("OAuth login successful for user: {}", username);

        Map<String, String> response = new HashMap<>();
        response.put(FIELD_MESSAGE, MSG_LOGIN_SUCCESS);
        response.put(FIELD_USERNAME, username != null ? username : MSG_UNKNOWN);

        return response;
    }

    /**
     * Debug endpoint for inspecting OAuth 2.0 access tokens.
     *
     * <p><strong>WARNING:</strong> This endpoint exposes sensitive authentication
     * information and should ONLY be enabled in development environments.
     * Consider removing or securing this endpoint in production.
     *
     * <p>Returns information about the current OAuth2 authentication including:
     * <ul>
     *   <li>Token presence and basic metadata (not the actual token value)</li>
     *   <li>Token expiration time</li>
     *   <li>Granted OAuth scopes</li>
     *   <li>Principal and registration details</li>
     * </ul>
     *
     * @param authentication the OAuth2 authentication token, or {@code null} if not authenticated
     * @param user the authenticated OAuth2 user, or {@code null} if not authenticated
     * @return response entity containing token debug information or error details
     */
    @GetMapping("/token-debug")
    public ResponseEntity<Map<String, Object>> debugToken(
            OAuth2AuthenticationToken authentication,
            @AuthenticationPrincipal OAuth2User user) {

        // Early return if not authenticated
        if (authentication == null) {
            log.warn("Token debug endpoint accessed without authentication");
            return ResponseEntity.ok(Map.of(FIELD_ERROR, MSG_NOT_AUTHENTICATED));
        }

        String principalName = authentication.getName();
        String registrationId = authentication.getAuthorizedClientRegistrationId();

        log.info("Principal name: {}", principalName);
        log.info("Registration ID: {}", registrationId);

        if (user != null) {
            log.info("User getName: {}", user.getName());
        }

        // Load the authorized client with null checks
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                registrationId,
                principalName
        );

        if (authorizedClient == null) {
            log.warn("No authorized client found for principal: {}, registrationId: {}",
                    principalName, registrationId);
            return ResponseEntity.ok(Map.of(
                    FIELD_ERROR, MSG_NO_CLIENT,
                    FIELD_PRINCIPAL_NAME, principalName,
                    FIELD_REGISTRATION_ID, registrationId
            ));
        }

        // Check for access token
        if (authorizedClient.getAccessToken() == null) {
            log.error("Authorized client exists but access token is null for principal: {}",
                    principalName);
            return ResponseEntity.ok(Map.of(
                    FIELD_ERROR, MSG_NO_TOKEN,
                    FIELD_PRINCIPAL_NAME, principalName
            ));
        }

        // Extract token information safely
        String token = authorizedClient.getAccessToken().getTokenValue();
        int tokenLength = token != null ? token.length() : 0;
        String tokenPrefix = extractTokenPrefix(token);

        Map<String, Object> debugInfo = new HashMap<>();
        debugInfo.put(FIELD_HAS_TOKEN, true);
        debugInfo.put(FIELD_TOKEN_LENGTH, tokenLength);
        debugInfo.put(FIELD_TOKEN_PREFIX, tokenPrefix);
        debugInfo.put(FIELD_EXPIRES_AT, authorizedClient.getAccessToken().getExpiresAt());
        debugInfo.put(FIELD_SCOPES, authorizedClient.getAccessToken().getScopes());
        debugInfo.put(FIELD_PRINCIPAL_NAME, principalName);

        return ResponseEntity.ok(debugInfo);
    }

    /**
     * Safely extracts a prefix from an OAuth2 access token for logging purposes.
     *
     * <p>Returns the first {@value #TOKEN_PREFIX_LENGTH} characters of the token
     * followed by ellipsis, or the full token if shorter. Returns "N/A" if token is null.
     *
     * @param token the access token value, may be {@code null}
     * @return a safe prefix of the token suitable for logging
     */
    private String extractTokenPrefix(String token) {
        if (token == null || token.isEmpty()) {
            return "N/A";
        }

        int prefixLength = Math.min(TOKEN_PREFIX_LENGTH, token.length());
        return token.substring(0, prefixLength) + TOKEN_SUFFIX;
    }
}