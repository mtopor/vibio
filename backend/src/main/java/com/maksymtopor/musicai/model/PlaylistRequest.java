package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class PlaylistRequest {

    @NotBlank(message = "Playlist name is required")
    @Size(min = 3, max = 100, message = "Playlist name must be between 3 and 100 characters")
    private String playlistName;

    @NotEmpty(message = "At least one song is required")
    private List<Song> songs;
}