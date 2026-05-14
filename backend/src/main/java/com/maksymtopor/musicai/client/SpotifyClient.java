package com.maksymtopor.musicai.client;

import com.maksymtopor.musicai.exception.SpotifyApiException;
import com.maksymtopor.musicai.model.spotify.SpotifyPlaylistResponse;
import com.maksymtopor.musicai.model.spotify.SpotifySearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class SpotifyClient {

    private static final String SPOTIFY_URL_TEMPLATE = "https://open.spotify.com/playlist/%s";

    private final WebClient spotifyWebClient;

    public String searchTrack(String query, String accessToken) {
        log.info("Searching Spotify for: '{}'", query);
        try {
            SpotifySearchResponse response = spotifyWebClient
                    .get()
                    .uri(uriBuilder -> uriBuilder
                            .path("/search")
                            .queryParam("q", query)
                            .queryParam("type", "track")
                            .queryParam("limit", 1)
                            .build())
                    .header("Authorization", "Bearer " + accessToken)
                    .retrieve()
                    .bodyToMono(SpotifySearchResponse.class)
                    .block();

            if (response == null
                    || response.getTracks() == null
                    || response.getTracks().getItems() == null
                    || response.getTracks().getItems().isEmpty()) {
                log.warn("No track found for: '{}'", query);
                return null;
            }

            String trackUri = response.getTracks().getItems().get(0).getUri();
            log.info("Found track URI: {}", trackUri);
            return trackUri;

        } catch (Exception e) {
            log.error("Failed to search Spotify for: '{}'", query, e);
            throw new SpotifyApiException("Failed to search for track: " + query, e);
        }
    }

    public String createPlaylist(String userId, String name, String description, String accessToken) {
        log.info("Creating Spotify playlist '{}' for user '{}'", name, userId);
        try {
            SpotifyPlaylistResponse response = spotifyWebClient
                    .post()
                    .uri("/users/{userId}/playlists", userId)
                    .header("Authorization", "Bearer " + accessToken)
                    .bodyValue(Map.of(
                            "name", name,
                            "description", description,
                            "public", true
                    ))
                    .retrieve()
                    .bodyToMono(SpotifyPlaylistResponse.class)
                    .block();

            if (response == null || response.getId() == null) {
                throw new SpotifyApiException("Playlist creation returned no ID");
            }

            log.info("Created playlist with ID: {}", response.getId());
            return response.getId();

        } catch (SpotifyApiException e) {
            throw e;
        } catch (Exception e) {
            log.error("Failed to create Spotify playlist '{}'", name, e);
            throw new SpotifyApiException("Failed to create playlist", e);
        }
    }

    public void addTracksToPlaylist(String playlistId, List<String> trackUris, String accessToken) {
        if (trackUris.isEmpty()) return;
        log.info("Adding {} tracks to playlist '{}'", trackUris.size(), playlistId);
        try {
            spotifyWebClient
                    .post()
                    .uri("/playlists/{playlistId}/tracks", playlistId)
                    .header("Authorization", "Bearer " + accessToken)
                    .bodyValue(Map.of("uris", trackUris))
                    .retrieve()
                    .toBodilessEntity()
                    .block();

            log.info("Successfully added {} tracks to playlist '{}'", trackUris.size(), playlistId);
        } catch (Exception e) {
            log.error("Failed to add tracks to playlist '{}'", playlistId, e);
            throw new SpotifyApiException("Failed to add tracks to playlist", e);
        }
    }

    public String getPlaylistUrl(String playlistId) {
        return String.format(SPOTIFY_URL_TEMPLATE, playlistId);
    }
}
