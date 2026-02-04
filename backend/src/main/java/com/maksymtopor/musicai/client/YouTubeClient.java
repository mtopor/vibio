package com.maksymtopor.musicai.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maksymtopor.musicai.exception.YouTubeChannelRequiredException;
import com.maksymtopor.musicai.model.youtube.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
@Slf4j
public class YouTubeClient {

    @Value("${youtube.api-url}")
    private String youtubeApiUrl;

    private final WebClient youtubeWebClient;
    private final ObjectMapper objectMapper;

    /**
     * Search for a video by query (song title + artist)
     * Returns the first video ID found, or null if not found
     */
    public String searchVideo(String query, String accessToken) {
        log.info("Searching YouTube for: {}", query);

        try {
            YouTubeSearchResponse response = youtubeWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("part", "snippet")
                            .queryParam("q", query)
                            .queryParam("type", "video")
                            .queryParam("maxResults", 1)
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(YouTubeSearchResponse.class)
                    .block();

            if (response != null && response.getItems() != null && !response.getItems().isEmpty()) {
                String videoId = response.getItems().get(0).getId().getVideoId();
                log.info("Found video: {}", videoId);
                return videoId;
            }

            log.warn("No video found for query: {}", query);
            return null;

        } catch (Exception e) {
            log.error("Error searching YouTube for: {}", query, e);
            return null;
        }
    }

    /**
     * Create a new playlist in user's YouTube account
     * Returns playlist ID
     */
    public String createPlaylist(String title, String description, String accessToken) {
        log.info("Creating YouTube playlist: {}", title);
        log.info("🔑 Token length: {}, starts with: {}",
                accessToken.length(),
                accessToken.substring(0, Math.min(20, accessToken.length())));

        CreatePlaylistRequest request = new CreatePlaylistRequest(
                new CreatePlaylistRequest.Snippet(title, description),
                new CreatePlaylistRequest.Status("public")
        );

        try {
            String fullUrl = youtubeApiUrl + "/playlists?part=snippet,status";
            log.info("📡 Calling: {}", fullUrl);

            CreatePlaylistResponse response = youtubeWebClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/playlists")
                            .queryParam("part", "snippet,status")
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .header("Accept", "application/json")
                    .header("Content-Type", "application/json")
                    .bodyValue(request)
                    .retrieve()
                    .onStatus(
                            status -> status.is4xxClientError() || status.is5xxServerError(),
                            clientResponse -> clientResponse.bodyToMono(String.class)
                                    .flatMap(errorBody -> {
                                        log.error("❌ YouTube API Error Response:");
                                        log.error("Status: {}", clientResponse.statusCode());
                                        log.error("Body: {}", errorBody);

                                        // Check for youtubeSignupRequired error
                                        if (errorBody.contains("youtubeSignupRequired")) {
                                            return Mono.error(new YouTubeChannelRequiredException(
                                                    "You need to create a YouTube channel before creating playlists. " +
                                                            "Please visit https://www.youtube.com and create a channel, then try again."
                                            ));
                                        }

                                        return Mono.error(new RuntimeException("YouTube API error: " + errorBody));
                                    })
                    )
                    .bodyToMono(CreatePlaylistResponse.class)
                    .block();

            if (response != null && response.getId() != null) {
                log.info("✅ Created playlist with ID: {}", response.getId());
                return response.getId();
            }

            throw new RuntimeException("Failed to create playlist: No ID returned");

        } catch (YouTubeChannelRequiredException e) {
            // Re-throw to be caught by GlobalExceptionHandler
            throw e;
        } catch (Exception e) {
            log.error("💥 Exception during playlist creation", e);
            throw new RuntimeException("Failed to create YouTube playlist", e);
        }
    }

    /**
     * Add a video to a playlist
     * Returns true if successful, false otherwise
     */
    public boolean addVideoToPlaylist(String playlistId, String videoId, String accessToken) {
        log.info("Adding video {} to playlist {}", videoId, playlistId);

        AddVideoRequest request = new AddVideoRequest(
                new AddVideoRequest.Snippet(
                        playlistId,
                        new AddVideoRequest.Snippet.ResourceId("youtube#video", videoId)
                )
        );

        try {
            youtubeWebClient
                    .post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/playlistItems")
                            .queryParam("part", "snippet")
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .bodyValue(request)
                    .retrieve()
                    .bodyToMono(String.class)
                    .block();

            log.info("Successfully added video to playlist");
            return true;

        } catch (Exception e) {
            log.error("Error adding video {} to playlist {}", videoId, playlistId, e);
            return false;
        }
    }
}