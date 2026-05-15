package com.maksymtopor.musicai.model;

public record PlaylistResponse(
        String playlistId,
        String playlistUrl,
        int songsAdded,
        int songsNotFound
) {}
