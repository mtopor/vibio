package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.YouTubeClient;
import com.maksymtopor.musicai.exception.PlaylistException;
import com.maksymtopor.musicai.exception.YouTubeApiException;
import com.maksymtopor.musicai.model.PlaylistRequest;
import com.maksymtopor.musicai.model.PlaylistResponse;
import com.maksymtopor.musicai.model.Song;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * Service for creating and managing YouTube music playlists.
 *
 * <p>This service orchestrates the playlist creation workflow:
 * <ol>
 *   <li>Validates playlist request and authentication</li>
 *   <li>Creates an empty YouTube playlist</li>
 *   <li>Searches YouTube for each requested song</li>
 *   <li>Adds found videos to the playlist</li>
 *   <li>Returns summary with success/failure counts</li>
 * </ol>
 *
 * <p>The service handles partial failures gracefully - if some songs
 * cannot be found or added, the operation continues and reports statistics
 * in the response.
 *
 * <p>Key features:
 * <ul>
 *   <li>Input validation at service boundary</li>
 *   <li>Graceful handling of song search failures</li>
 *   <li>Detailed success/failure tracking</li>
 *   <li>YouTube API error propagation</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class PlaylistService {

    // Default playlist metadata
    private static final String DEFAULT_PLAYLIST_DESCRIPTION = "AI-generated playlist created by MusicAI";

    // YouTube URL template
    private static final String YOUTUBE_PLAYLIST_URL_TEMPLATE = "https://www.youtube.com/playlist?list=%s";

    // Error messages
    private static final String ERR_NULL_REQUEST = "Playlist request cannot be null";
    private static final String ERR_NULL_ACCESS_TOKEN = "Access token cannot be null";
    private static final String ERR_EMPTY_ACCESS_TOKEN = "Access token cannot be empty";
    private static final String ERR_NULL_PLAYLIST_NAME = "Playlist name cannot be null";
    private static final String ERR_EMPTY_PLAYLIST_NAME = "Playlist name cannot be empty";
    private static final String ERR_NULL_SONGS = "Songs list cannot be null";
    private static final String ERR_EMPTY_SONGS = "Songs list cannot be empty";
    private static final String ERR_TOO_MANY_SONGS = "Too many songs requested (maximum %d)";
    private static final String ERR_PLAYLIST_CREATION_FAILED = "Failed to create playlist";

    // Business constraints
    private static final int MAX_SONGS_PER_PLAYLIST = 50;
    private static final int MIN_SONGS_PER_PLAYLIST = 1;

    private final YouTubeClient youtubeClient;

    /**
     * Creates a YouTube playlist with the requested songs.
     *
     * <p>This method performs the following steps:
     * <ol>
     *   <li>Validates the request and access token</li>
     *   <li>Creates an empty YouTube playlist with the specified name</li>
     *   <li>For each song, searches YouTube and adds the first matching video</li>
     *   <li>Tracks success and failure counts</li>
     *   <li>Returns response with playlist URL and statistics</li>
     * </ol>
     *
     * <p>The operation is best-effort for individual songs - if a song cannot be
     * found or added, the operation continues with remaining songs. The response
     * includes counts of successfully added songs and failures.
     *
     * <p>Example usage:
     * <pre>
     * PlaylistRequest request = new PlaylistRequest();
     * request.setPlaylistName("My Workout Mix");
     * request.setSongs(songList);
     *
     * PlaylistResponse response = playlistService.createPlaylist(request, token);
     * // response contains playlistId, URL, and success/failure counts
     * </pre>
     *
     * @param request the playlist request containing name and songs list
     * @param accessToken OAuth2 access token with YouTube API permissions
     * @return response containing playlist ID, URL, and operation statistics
     * @throws IllegalArgumentException if request or token is invalid
     * @throws PlaylistException if playlist creation fails
     */
    public PlaylistResponse createPlaylist(PlaylistRequest request, String accessToken) {
        // Validate inputs at service boundary
        validatePlaylistRequest(request);
        validateAccessToken(accessToken);

        String playlistName = request.getPlaylistName().trim();
        log.info("Creating playlist: '{}' with {} songs", playlistName, request.getSongs().size());

        try {
            // Step 1: Create empty playlist
            String playlistId = youtubeClient.createPlaylist(
                    playlistName,
                    DEFAULT_PLAYLIST_DESCRIPTION,
                    accessToken
            );

            log.info("Created empty playlist with ID: {}", playlistId);

            // Step 2: Search and add each song
            PlaylistStats stats = addSongsToPlaylist(playlistId, request.getSongs(), accessToken);

            log.info("Playlist creation complete: {} songs added, {} failed",
                    stats.songsAdded, stats.songsFailed);

            // Step 3: Build and return response
            String playlistUrl = buildPlaylistUrl(playlistId);
            return new PlaylistResponse(
                    playlistId,
                    playlistUrl,
                    stats.songsAdded,
                    stats.songsFailed
            );

        } catch (YouTubeApiException e) {
            // Wrap YouTube-specific exception in service-layer exception
            log.error("YouTube API error while creating playlist: '{}'", playlistName, e);
            throw new PlaylistException(ERR_PLAYLIST_CREATION_FAILED, e);
        }
    }

    /**
     * Adds songs to an existing playlist by searching and adding videos.
     *
     * <p>For each song:
     * <ol>
     *   <li>Constructs search query from title and artist</li>
     *   <li>Searches YouTube for matching video</li>
     *   <li>Adds video to playlist if found</li>
     *   <li>Logs and continues on failures</li>
     * </ol>
     *
     * @param playlistId the ID of the target playlist
     * @param songs the list of songs to add
     * @param accessToken OAuth2 access token
     * @return statistics about successful and failed additions
     */
    private PlaylistStats addSongsToPlaylist(String playlistId, List<Song> songs, String accessToken) {
        int songsAdded = 0;
        int songsFailed = 0;

        for (Song song : songs) {
            try {
                // Validate song has required fields
                if (!isValidSong(song)) {
                    log.warn("Skipping invalid song: {}", song);
                    songsFailed++;
                    continue;
                }

                // Construct search query
                String query = buildSearchQuery(song);
                log.debug("Searching for: '{}'", query);

                // Search for video
                String videoId = youtubeClient.searchVideo(query, accessToken);

                if (videoId == null) {
                    log.warn("No video found for: '{}'", query);
                    songsFailed++;
                    continue;
                }

                // Add video to playlist (now throws exception on failure)
                youtubeClient.addVideoToPlaylist(playlistId, videoId, accessToken);
                log.debug("Added video '{}' to playlist", videoId);
                songsAdded++;

            } catch (Exception e) {
                // Log error but continue with remaining songs
                log.error("Failed to add song '{}' by '{}' to playlist",
                        song.getTitle(), song.getArtist(), e);
                songsFailed++;
            }
        }

        return new PlaylistStats(songsAdded, songsFailed);
    }

    /**
     * Validates that a song has required fields for search.
     *
     * @param song the song to validate
     * @return true if song has title and artist, false otherwise
     */
    private boolean isValidSong(Song song) {
        if (song == null) {
            return false;
        }

        if (song.getTitle() == null || song.getTitle().trim().isEmpty()) {
            return false;
        }

        if (song.getArtist() == null || song.getArtist().trim().isEmpty()) {
            return false;
        }

        return true;
    }

    /**
     * Builds a YouTube search query from song information.
     *
     * <p>Combines title and artist with space separator for optimal search results.
     *
     * @param song the song containing title and artist
     * @return formatted search query
     */
    private String buildSearchQuery(Song song) {
        return song.getTitle().trim() + " " + song.getArtist().trim();
    }

    /**
     * Builds the full YouTube playlist URL from playlist ID.
     *
     * @param playlistId the YouTube playlist ID
     * @return full playlist URL
     */
    private String buildPlaylistUrl(String playlistId) {
        return String.format(YOUTUBE_PLAYLIST_URL_TEMPLATE, playlistId);
    }

    /**
     * Validates the playlist request.
     *
     * @param request the playlist request to validate
     * @throws IllegalArgumentException if request is invalid
     */
    private void validatePlaylistRequest(PlaylistRequest request) {
        if (request == null) {
            throw new IllegalArgumentException(ERR_NULL_REQUEST);
        }

        // Validate playlist name
        if (request.getPlaylistName() == null) {
            throw new IllegalArgumentException(ERR_NULL_PLAYLIST_NAME);
        }

        String playlistName = request.getPlaylistName().trim();
        if (playlistName.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_PLAYLIST_NAME);
        }

        // Validate songs list
        if (request.getSongs() == null) {
            throw new IllegalArgumentException(ERR_NULL_SONGS);
        }

        if (request.getSongs().isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_SONGS);
        }

        if (request.getSongs().size() > MAX_SONGS_PER_PLAYLIST) {
            throw new IllegalArgumentException(
                    String.format(ERR_TOO_MANY_SONGS, MAX_SONGS_PER_PLAYLIST)
            );
        }
    }

    /**
     * Validates the OAuth2 access token.
     *
     * @param accessToken the access token to validate
     * @throws IllegalArgumentException if token is invalid
     */
    private void validateAccessToken(String accessToken) {
        if (accessToken == null) {
            throw new IllegalArgumentException(ERR_NULL_ACCESS_TOKEN);
        }

        String trimmed = accessToken.trim();
        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_ACCESS_TOKEN);
        }
    }

    /**
     * Internal class for tracking playlist creation statistics.
     *
     * <p>Used to return multiple values from the addSongsToPlaylist method.
     */
    private static class PlaylistStats {
        final int songsAdded;
        final int songsFailed;

        PlaylistStats(int songsAdded, int songsFailed) {
            this.songsAdded = songsAdded;
            this.songsFailed = songsFailed;
        }
    }
}