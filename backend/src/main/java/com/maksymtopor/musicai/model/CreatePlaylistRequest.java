package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;
import java.util.List;

@Data
public class CreatePlaylistRequest {
    @NotBlank
    private String playlistName;

    @NotEmpty
    private List<Song> songs;
}