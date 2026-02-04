package com.maksymtopor.musicai.model;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PlaylistResponse {
    private String playlistId;
    private String playlistUrl;
    private int songsAdded;
    private int songsNotFound;
}