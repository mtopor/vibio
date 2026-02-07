package com.maksymtopor.musicai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response object for playlist creation.
 *
 * <p>Contains the created playlist details and statistics about
 * songs that were successfully added versus those that failed.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlaylistResponse {

    /**
     * The unique ID of the created playlist.
     */
    private String playlistId;

    /**
     * The full URL to the playlist on YouTube.
     */
    private String playlistUrl;

    /**
     * Number of songs successfully added to the playlist.
     */
    private int songsAdded;

    /**
     * Number of songs that could not be found or added.
     */
    private int songsNotFound;
}