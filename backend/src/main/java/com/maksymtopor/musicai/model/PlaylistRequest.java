package com.maksymtopor.musicai.model;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request object for playlist operations.
 *
 * <p>Contains the playlist name and list of songs to include.
 * Validated using Bean Validation annotations.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class PlaylistRequest {

    /**
     * The name of the playlist.
     *
     * <p>Must be between 3 and 100 characters.
     */
    @NotBlank(message = "Playlist name is required")
    @Size(min = 3, max = 100, message = "Playlist name must be between 3 and 100 characters")
    private String playlistName;

    /**
     * The list of songs to add to the playlist.
     *
     * <p>Must contain at least one song.
     */
    @NotEmpty(message = "At least one song is required")
    @Size(max = 50, message = "Cannot add more than 50 songs to a playlist")
    @Valid
    private List<Song> songs;
}