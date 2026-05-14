package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.SpotifyClient;
import com.maksymtopor.musicai.exception.PlaylistException;
import com.maksymtopor.musicai.exception.SpotifyApiException;
import com.maksymtopor.musicai.model.PlaylistRequest;
import com.maksymtopor.musicai.model.PlaylistResponse;
import com.maksymtopor.musicai.model.Song;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PlaylistService {

    private static final String DEFAULT_DESCRIPTION = "AI-generated playlist created by MusicAI";
    private static final int MAX_SONGS = 50;

    private final SpotifyClient spotifyClient;

    public PlaylistResponse createPlaylist(PlaylistRequest request, String userId, String accessToken) {
        validateRequest(request);

        String name = request.getPlaylistName().trim();
        log.info("Creating playlist '{}' with {} songs for user '{}'", name, request.getSongs().size(), userId);

        try {
            String playlistId = spotifyClient.createPlaylist(userId, name, DEFAULT_DESCRIPTION, accessToken);

            List<String> trackUris = new ArrayList<>();
            int failed = 0;

            for (Song song : request.getSongs()) {
                if (!isValid(song)) {
                    failed++;
                    continue;
                }
                try {
                    String query = "track:" + song.getTitle().trim() + " artist:" + song.getArtist().trim();
                    String uri = spotifyClient.searchTrack(query, accessToken);
                    if (uri != null) {
                        trackUris.add(uri);
                    } else {
                        failed++;
                    }
                } catch (Exception e) {
                    log.error("Failed to find '{}' by '{}'", song.getTitle(), song.getArtist(), e);
                    failed++;
                }
            }

            if (!trackUris.isEmpty()) {
                spotifyClient.addTracksToPlaylist(playlistId, trackUris, accessToken);
            }

            log.info("Playlist created: {} added, {} failed", trackUris.size(), failed);
            return new PlaylistResponse(playlistId, spotifyClient.getPlaylistUrl(playlistId), trackUris.size(), failed);

        } catch (SpotifyApiException e) {
            throw new PlaylistException("Failed to create playlist", e);
        }
    }

    private boolean isValid(Song song) {
        return song != null
                && song.getTitle() != null && !song.getTitle().trim().isEmpty()
                && song.getArtist() != null && !song.getArtist().trim().isEmpty();
    }

    private void validateRequest(PlaylistRequest request) {
        if (request == null) throw new IllegalArgumentException("Request cannot be null");
        if (request.getPlaylistName() == null || request.getPlaylistName().trim().isEmpty())
            throw new IllegalArgumentException("Playlist name cannot be empty");
        if (request.getSongs() == null || request.getSongs().isEmpty())
            throw new IllegalArgumentException("Songs list cannot be empty");
        if (request.getSongs().size() > MAX_SONGS)
            throw new IllegalArgumentException("Too many songs (max " + MAX_SONGS + ")");
    }
}
