package com.maksymtopor.musicai.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * Custom OAuth 2.0 login success handler.
 *
 * <p>Handles the redirect flow after successful Google OAuth authentication.
 * Redirects users back to the frontend application so they can continue
 * their workflow (e.g., creating playlists).
 *
 * <p>This handler:
 * <ul>
 *   <li>Logs successful authentication events</li>
 *   <li>Extracts user information from OAuth2 principal</li>
 *   <li>Redirects to configured frontend URL</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Component
@Slf4j
public class OAuth2LoginSuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    // Spotify uses display_name instead of name
    private static final String OAUTH_ATTR_NAME = "display_name";

    // Log messages
    private static final String LOG_LOGIN_SUCCESS = "User logged in successfully: '{}'";
    private static final String LOG_INVALID_PRINCIPAL = "Authentication principal is not an OAuth2User";
    private static final String LOG_REDIRECT = "Redirecting authenticated user to frontend: {}";

    // Fallback values
    private static final String UNKNOWN_USER = "Unknown";

    @Value("${app.frontend-url}")
    private String frontendUrl;

    /**
     * Handles successful OAuth 2.0 authentication by redirecting to the frontend.
     *
     * <p>This method is called by Spring Security after successful OAuth2 login.
     * It extracts user information, logs the event, and redirects the user back
     * to the frontend application.
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @param authentication the authentication object containing OAuth2 user details
     * @throws IOException if redirect fails
     */
    @Override
    public void onAuthenticationSuccess(HttpServletRequest request,
                                        HttpServletResponse response,
                                        Authentication authentication) throws IOException {

        // Extract and log user information
        String username = extractUsername(authentication);
        log.info(LOG_LOGIN_SUCCESS, username);

        // Redirect to frontend
        if (log.isDebugEnabled()) {
            log.debug(LOG_REDIRECT, frontendUrl);
        }

        getRedirectStrategy().sendRedirect(request, response, frontendUrl + "?login=success");
    }

    /**
     * Safely extracts username from OAuth2 authentication.
     *
     * @param authentication the authentication object
     * @return the username, or "Unknown" if not available
     */
    private String extractUsername(Authentication authentication) {
        if (authentication == null) {
            log.warn("Authentication object is null");
            return UNKNOWN_USER;
        }

        if (!(authentication.getPrincipal() instanceof OAuth2User)) {
            log.warn(LOG_INVALID_PRINCIPAL);
            return UNKNOWN_USER;
        }

        OAuth2User user = (OAuth2User) authentication.getPrincipal();
        String username = user.getAttribute(OAUTH_ATTR_NAME);

        return username != null ? username : UNKNOWN_USER;
    }
}