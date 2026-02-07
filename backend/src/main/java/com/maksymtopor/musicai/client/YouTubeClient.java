package com.maksymtopor.musicai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maksymtopor.musicai.exception.YouTubeApiException;
import com.maksymtopor.musicai.exception.YouTubeChannelRequiredException;
import com.maksymtopor.musicai.model.youtube.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

/**
 * Client for interacting with the YouTube Data API v3.
 *
 * <p>This client provides operations for:
 * <ul>
 *   <li>Searching for videos by query</li>
 *   <li>Creating playlists in user's YouTube account</li>
 *   <li>Adding videos to existing playlists</li>
 * </ul>
 *
 * <p>All operations require a valid OAuth2 access token with appropriate
 * YouTube API scopes (youtube.force-ssl for full access).
 *
 * <p>Key features:
 * <ul>
 *   <li>Input validation for all parameters</li>
 *   <li>Comprehensive error handling with custom exceptions</li>
 *   <li>Special handling for YouTube channel requirement errors</li>
 *   <li>Detailed logging for debugging API interactions</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class YouTubeClient {

    // YouTube API parameters
    private static final String PARAM_PART = "part";
    private static final String PARAM_QUERY = "q";
    private static final String PARAM_TYPE = "type";
    private static final String PARAM_MAX_RESULTS = "maxResults";

    // YouTube API values
    private static final String PART_SNIPPET = "snippet";
    private static final String PART_SNIPPET_STATUS = "snippet,status";
    private static final String TYPE_VIDEO = "video";
    private static final String PLAYLIST_STATUS_PUBLIC = "public";
    private static final int MAX_SEARCH_RESULTS = 1;

    // API paths
    private static final String PATH_SEARCH = "/search";
    private static final String PATH_PLAYLISTS = "/playlists";
    private static final String PATH_PLAYLIST_ITEMS = "/playlistItems";

    // Headers
    private static final String HEADER_AUTHORIZATION = "Authorization";
    private static final String HEADER_BEARER_PREFIX = "Bearer ";
    private static final String HEADER_ACCEPT = "Accept";
    private static final String HEADER_CONTENT_TYPE = "Content-Type";
    private static final String CONTENT_TYPE_JSON = "application/json";

    // Error messages
    private static final String ERR_NULL_QUERY = "Search query cannot be null";
    private static final String ERR_EMPTY_QUERY = "Search query cannot be empty";
    private static final String ERR_NULL_TOKEN = "Access token cannot be null";
    private static final String ERR_EMPTY_TOKEN = "Access token cannot be empty";
    private static final String ERR_NULL_TITLE = "Playlist title cannot be null";
    private static final String ERR_EMPTY_TITLE = "Playlist title cannot be empty";
    private static final String ERR_NULL_DESCRIPTION = "Playlist description cannot be null";
    private static final String ERR_NULL_PLAYLIST_ID = "Playlist ID cannot be null";
    private static final String ERR_EMPTY_PLAYLIST_ID = "Playlist ID cannot be empty";
    private static final String ERR_NULL_VIDEO_ID = "Video ID cannot be null";
    private static final String ERR_EMPTY_VIDEO_ID = "Video ID cannot be empty";
    private static final String ERR_NO_VIDEO_FOUND = "No video found for query: ";
    private static final String ERR_VIDEO_SEARCH_FAILED = "Failed to search for video: ";
    private static final String ERR_PLAYLIST_CREATION_FAILED = "Failed to create YouTube playlist";
    private static final String ERR_NO_PLAYLIST_ID = "Failed to create playlist: No ID returned";
    private static final String ERR_ADD_VIDEO_FAILED = "Failed to add video to playlist";
    private static final String ERR_YOUTUBE_API_ERROR = "YouTube API error: ";
    private static final String ERR_YOUTUBE_SIGNUP_REQUIRED = "youtubeSignupRequired";

    // YouTube channel requirement message
    private static final String MSG_CHANNEL_REQUIRED =
            "You need to create a YouTube channel before creating playlists. " +
                    "Please visit https://www.youtube.com and create a channel, then try again.";

    // Validation constraints
    private static final int MAX_QUERY_LENGTH = 200;
    private static final int MAX_TITLE_LENGTH = 150;

    @Value("${youtube.api-url}")
    private String youtubeApiUrl;

    private final WebClient youtubeWebClient;
    private final ObjectMapper objectMapper;

    /**
     * Searches YouTube for a video matching the given query.
     *
     * <p>Returns the video ID of the first matching result. This is typically used
     * to find videos by song title and artist name for playlist creation.
     *
     * <p>The search is limited to {@value #MAX_SEARCH_RESULTS} result for performance.
     *
     * @param query the search query (e.g., "Song Title Artist Name")
     * @param accessToken OAuth2 access token with YouTube API permissions
     * @return the video ID of the first matching video, or {@code null} if not found
     * @throws IllegalArgumentException if query or token is invalid
     * @throws YouTubeApiException if the API call fails
     */
    public String searchVideo(String query, String accessToken) {
        // Validate inputs
        validateQuery(query);
        validateAccessToken(accessToken);

        log.info("Searching YouTube for: '{}'", query.trim());

        try {
            YouTubeSearchResponse response = youtubeWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path(PATH_SEARCH)
                            .queryParam(PARAM_PART, PART_SNIPPET)
                            .queryParam(PARAM_QUERY, query.trim())
                            .queryParam(PARAM_TYPE, TYPE_VIDEO)
                            .queryParam(PARAM_MAX_RESULTS, MAX_SEARCH_RESULTS)
                            .build())
                    .header(HEADER_AUTHORIZATION, createAuthHeader(accessToken))
                    .retrieve()
                    .bodyToMono(YouTubeSearchResponse.class)
                    .block();

            // Validate response
            if (response == null || response.getItems() == null || response.getItems().isEmpty()) {
                log.warn("No video found for query: '{}'", query.trim());
                return null;
            }

            String videoId = response.getItems().get(0).getId().getVideoId();
            log.info("Found video ID: {}", videoId);
            return videoId;

        } catch (Exception e) {
            log.error("Error searching YouTube for: '{}'", query.trim(), e);
            throw new YouTubeApiException(ERR_VIDEO_SEARCH_FAILED + query.trim(), e);
        }
    }

    /**
     * Creates a new playlist in the user's YouTube account.
     *
     * <p>The playlist is created as public by default. Users must have a YouTube
     * channel before they can create playlists - if they don't, this method throws
     * a {@link YouTubeChannelRequiredException} with instructions.
     *
     * @param title the playlist title (max {@value #MAX_TITLE_LENGTH} characters)
     * @param description the playlist description (optional, can be empty)
     * @param accessToken OAuth2 access token with YouTube API permissions
     * @return the ID of the newly created playlist
     * @throws IllegalArgumentException if title or token is invalid
     * @throws YouTubeChannelRequiredException if user doesn't have a YouTube channel
     * @throws YouTubeApiException if playlist creation fails for other reasons
     */
    public String createPlaylist(String title, String description, String accessToken) {
        // Validate inputs
        validatePlaylistTitle(title);
        if (description == null) {
            throw new IllegalArgumentException(ERR_NULL_DESCRIPTION);
        }
        validateAccessToken(accessToken);

        log.info("Creating YouTube playlist: '{}'", title.trim());

        // Build request
        CreatePlaylistRequest request = new CreatePlaylistRequest(
                new CreatePlaylistRequest.Snippet(title.trim(), description.trim()),
                new CreatePlaylistRequest.Status(PLAYLIST_STATUS_PUBLIC)
        );

        try {
            CreatePlaylistResponse response = youtubeWebClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path(PATH_PLAYLISTS)
                            .queryParam(PARAM_PART, PART_SNIPPET_STATUS)
                            .build())
                    .header(HEADER_AUTHORIZATION, createAuthHeader(accessToken))
                    .header(HEADER_ACCEPT, CONTENT_TYPE_JSON)
                    .header(HEADER_CONTENT_TYPE, CONTENT_TYPE_JSON)
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("YouTube API error - Status: {}", clientResponse.statusCode());
                                        log.error("YouTube API error - Body: {}", errorBody);

                                        // Check for YouTube channel requirement error
                                        if (errorBody.contains(ERR_YOUTUBE_SIGNUP_REQUIRED)) {
                                            return Mono.error(new YouTubeChannelRequiredException(MSG_CHANNEL_REQUIRED));
                                        }

                                        return Mono.error(new YouTubeApiException(ERR_YOUTUBE_API_ERROR + errorBody));
                                    })
                    )
                    .bodyToMono(CreatePlaylistResponse.class)
                    .block();

            // Validate response
            if (response == null || response.getId() == null) {
                log.error("YouTube API returned null or missing playlist ID");
                throw new YouTubeApiException(ERR_NO_PLAYLIST_ID);
            }

            log.info("Created playlist with ID: {}", response.getId());
            return response.getId();

        } catch (YouTubeChannelRequiredException e) {
            // Re-throw to be caught by GlobalExceptionHandler
            throw e;
        } catch (Exception e) {
            log.error("Exception during playlist creation", e);
            throw new YouTubeApiException(ERR_PLAYLIST_CREATION_FAILED, e);
        }
    }

    /**
     * Adds a video to an existing YouTube playlist.
     *
     * <p>The video must be publicly accessible and the user must own the playlist
     * or have permission to modify it.
     *
     * @param playlistId the ID of the target playlist
     * @param videoId the ID of the video to add
     * @param accessToken OAuth2 access token with YouTube API permissions
     * @throws IllegalArgumentException if any parameter is invalid
     * @throws YouTubeApiException if the operation fails
     */
    public void addVideoToPlaylist(String playlistId, String videoId, String accessToken) {
        validatePlaylistId(playlistId);
        validateVideoId(videoId);
        validateAccessToken(accessToken);

        log.info("Adding video '{}' to playlist '{}'", videoId, playlistId);

        // Create the request body with correct structure
        Map<String, Object> request = new HashMap<>();

        Map<String, Object> snippet = new HashMap<>();
        snippet.put("playlistId", playlistId);

        Map<String, Object> resourceId = new HashMap<>();
        resourceId.put("kind", "youtube#video");
        resourceId.put("videoId", videoId);

        snippet.put("resourceId", resourceId);
        request.put("snippet", snippet);

        try {
            youtubeWebClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path(PATH_PLAYLIST_ITEMS)
                            .queryParam(PARAM_PART, PART_SNIPPET)
                            .build())
                    .header(HEADER_AUTHORIZATION, createAuthHeader(accessToken))
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();

            log.info("Successfully added video '{}' to playlist '{}'", videoId, playlistId);
        } catch (WebClientResponseException e) {
            log.error("Error adding video '{}' to playlist '{}': Status {}, Body: {}",
                    videoId, playlistId, e.getStatusCode(), e.getResponseBodyAsString());
            throw new YouTubeApiException(ERR_ADD_VIDEO_FAILED);
        }
    }

    /**
     * Validates a search query.
     *
     * @param query the search query
     * @throws IllegalArgumentException if query is null, empty, or too long
     */
    private void validateQuery(String query) {
        if (query == null) {
            throw new IllegalArgumentException(ERR_NULL_QUERY);
        }

        String trimmed = query.trim();

        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_QUERY);
        }

        if (trimmed.length() > MAX_QUERY_LENGTH) {
            throw new IllegalArgumentException(
                    "Query too long (max " + MAX_QUERY_LENGTH + " characters)"
            );
        }
    }

    /**
     * Validates an OAuth2 access token.
     *
     * @param token the access token
     * @throws IllegalArgumentException if token is null or empty
     */
    private void validateAccessToken(String token) {
        if (token == null) {
            throw new IllegalArgumentException(ERR_NULL_TOKEN);
        }

        String trimmed = token.trim();

        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_TOKEN);
        }
    }

    /**
     * Validates a playlist title.
     *
     * @param title the playlist title
     * @throws IllegalArgumentException if title is null, empty, or too long
     */
    private void validatePlaylistTitle(String title) {
        if (title == null) {
            throw new IllegalArgumentException(ERR_NULL_TITLE);
        }

        String trimmed = title.trim();

        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_TITLE);
        }

        if (trimmed.length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException(
                    "Title too long (max " + MAX_TITLE_LENGTH + " characters)"
            );
        }
    }

    /**
     * Validates a playlist ID.
     *
     * @param playlistId the playlist ID
     * @throws IllegalArgumentException if ID is null or empty
     */
    private void validatePlaylistId(String playlistId) {
        if (playlistId == null) {
            throw new IllegalArgumentException(ERR_NULL_PLAYLIST_ID);
        }

        if (playlistId.trim().isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_PLAYLIST_ID);
        }
    }

    /**
     * Validates a video ID.
     *
     * @param videoId the video ID
     * @throws IllegalArgumentException if ID is null or empty
     */
    private void validateVideoId(String videoId) {
        if (videoId == null) {
            throw new IllegalArgumentException(ERR_NULL_VIDEO_ID);
        }

        if (videoId.trim().isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_VIDEO_ID);
        }
    }

    /**
     * Creates the Authorization header value for YouTube API requests.
     *
     * @param accessToken the OAuth2 access token
     * @return formatted authorization header value (e.g., "Bearer abc123")
     */
    private String createAuthHeader(String accessToken) {
        return HEADER_BEARER_PREFIX + accessToken.trim();
    }
}