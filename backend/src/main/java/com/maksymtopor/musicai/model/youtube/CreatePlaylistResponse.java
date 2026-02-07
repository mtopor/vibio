package com.maksymtopor.musicai.model.youtube;

import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response object from YouTube playlist creation.
 *
 * <p>Returned by YouTube Data API v3 playlists.insert endpoint.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class CreatePlaylistResponse {

    /**
     * The unique ID of the created playlist.
     */
    private String id;

    /**
     * The snippet object containing playlist metadata.
     */
    private Snippet snippet;

    /**
     * Contains playlist metadata.
     */
    @Data
    @NoArgsConstructor
    public static class Snippet {

        /**
         * The title of the created playlist.
         */
        private String title;
    }
}