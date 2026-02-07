package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.PlaylistRequest;
import com.maksymtopor.musicai.model.PlaylistResponse;
import com.maksymtopor.musicai.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for YouTube playlist management operations.
 *
 * <p>This controller provides endpoints for creating YouTube playlists
 * using AI-generated song recommendations. All operations require OAuth2
 * authentication with YouTube API access.
 *
 * <p>Key features:
 * <ul>
 *   <li>OAuth2 authentication validation</li>
 *   <li>Access token retrieval and management</li>
 *   <li>Request validation via Bean Validation</li>
 *   <li>Graceful error handling for auth failures</li>
 * </ul>
 *
 * <p>Base path: {@code /api/playlists}
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
@Slf4j
public class PlaylistController {

    // OAuth2 attributes
    private static final String OAUTH_ATTR_NAME = "name";

    // Error messages
    private static final String ERR_NO_AUTH = "User is not authenticated";
    private static final String ERR_NO_CLIENT = "No authorized OAuth2 client found for user";
    private static final String ERR_NO_TOKEN = "No access token available";

    // Log messages
    private static final String LOG_CREATING_PLAYLIST = "Creating playlist for user: '{}'";
    private static final String LOG_NO_CLIENT_FOUND = "No authorized client found - RegistrationId: {}, Principal: {}";
    private static final String LOG_NO_TOKEN_FOUND = "No access token in authorized client";
    private static final String LOG_PLAYLIST_CREATED = "Playlist created successfully for user: '{}'";

    private final PlaylistService playlistService;
    private final OAuth2AuthorizedClientService authorizedClientService;

    /**
     * Creates a new YouTube playlist with AI-recommended songs.
     *
     * <p>This endpoint:
     * <ol>
     *   <li>Validates user authentication and OAuth2 token</li>
     *   <li>Retrieves YouTube API access token</li>
     *   <li>Delegates to {@link PlaylistService} to create playlist</li>
     *   <li>Returns playlist details with success/failure statistics</li>
     * </ol>
     *
     * <p>Example request:
     * <pre>
     * POST /api/playlists
     * {
     *   "playlistName": "My Workout Mix",
     *   "songs": [
     *     {"title": "Eye of the Tiger", "artist": "Survivor"},
     *     {"title": "Lose Yourself", "artist": "Eminem"}
     *   ]
     * }
     * </pre>
     *
     * <p>Example response:
     * <pre>
     * {
     *   "playlistId": "PLxxx...",
     *   "playlistUrl": "https://www.youtube.com/playlist?list=PLxxx...",
     *   "songsAdded": 8,
     *   "songsNotFound": 2
     * }
     * </pre>
     *
     * @param request the playlist creation request (validated)
     * @param authentication the OAuth2 authentication token (injected by Spring Security)
     * @param user the authenticated OAuth2 user (injected by Spring Security)
     * @return response entity containing playlist details and statistics
     * @throws IllegalStateException if authentication or token is invalid (handled by GlobalExceptionHandler)
     */
    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(
            @Valid @RequestBody PlaylistRequest request,
            OAuth2AuthenticationToken authentication,
            @AuthenticationPrincipal OAuth2User user) {

        // Extract username for logging
        String username = extractUsername(user);
        log.info(LOG_CREATING_PLAYLIST, username);

        // Log OAuth details at debug level for troubleshooting
        if (log.isDebugEnabled()) {
            log.debug("OAuth - Principal: {}", authentication.getName());
            log.debug("OAuth - Registration ID: {}", authentication.getAuthorizedClientRegistrationId());
        }

        // Retrieve access token (throws IllegalStateException if unavailable)
        String accessToken = getAccessToken(authentication);

        // Delegate to service layer
        PlaylistResponse response = playlistService.createPlaylist(request, accessToken);

        log.info(LOG_PLAYLIST_CREATED, username);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves the OAuth2 access token for the authenticated user.
     *
     * <p>This method:
     * <ol>
     *   <li>Validates authentication object is present</li>
     *   <li>Loads the authorized client from the client service</li>
     *   <li>Validates the client has an access token</li>
     *   <li>Returns the token value</li>
     * </ol>
     *
     * @param authentication the OAuth2 authentication token
     * @return the access token value
     * @throws IllegalStateException if authentication is null, client not found, or token unavailable
     */
    private String getAccessToken(OAuth2AuthenticationToken authentication) {
        if (authentication == null) {
            log.error("Authentication token is null");
            throw new IllegalStateException(ERR_NO_AUTH);
        }

        String registrationId = authentication.getAuthorizedClientRegistrationId();
        String principalName = authentication.getName();

        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                registrationId,
                principalName
        );

        if (authorizedClient == null) {
            log.error(LOG_NO_CLIENT_FOUND, registrationId, principalName);
            throw new IllegalStateException(ERR_NO_CLIENT);
        }

        if (authorizedClient.getAccessToken() == null) {
            log.error(LOG_NO_TOKEN_FOUND);
            throw new IllegalStateException(ERR_NO_TOKEN);
        }

        String token = authorizedClient.getAccessToken().getTokenValue();

        // Log token availability (not the token itself) at debug level
        if (log.isDebugEnabled()) {
            log.debug("Access token retrieved successfully");
        }

        return token;
    }

    /**
     * Safely extracts username from OAuth2 user principal.
     *
     * @param user the OAuth2 user
     * @return the username, or "Unknown" if not available
     */
    private String extractUsername(OAuth2User user) {
        if (user == null) {
            return "Unknown";
        }

        String username = user.getAttribute(OAUTH_ATTR_NAME);
        return username != null ? username : "Unknown";
    }
}