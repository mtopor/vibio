package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.YouTubeClient;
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

    private final YouTubeClient youtubeClient;

    public PlaylistResponse createPlaylist(PlaylistRequest request, String accessToken) {
        log.info("Creating playlist: {}", request.getPlaylistName());

        // 1. Create empty playlist
        String playlistId = youtubeClient.createPlaylist(
                request.getPlaylistName(),
                "AI-generated playlist via MusicAI",
                accessToken
        );

        // 2. Search and add each song
        int songsAdded = 0;
        int songsNotFound = 0;

        for (Song song : request.getSongs()) {
            String query = song.getTitle() + " " + song.getArtist();
            String videoId = youtubeClient.searchVideo(query, accessToken);

            if (videoId != null) {
                boolean added = youtubeClient.addVideoToPlaylist(playlistId, videoId, accessToken);
                if (added) {
                    songsAdded++;
                } else {
                    songsNotFound++;
                }
            } else {
                songsNotFound++;
            }
        }

        log.info("Playlist created: {} songs added, {} not found", songsAdded, songsNotFound);

        // 3. Build response
        String playlistUrl = "https://www.youtube.com/playlist?list=" + playlistId;

        return new PlaylistResponse(playlistId, playlistUrl, songsAdded, songsNotFound);
    }
}