package com.maksymtopor.musicai.model.youtube;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request object for creating a YouTube playlist.
 *
 * <p>Used with YouTube Data API v3 playlists.insert endpoint.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreatePlaylistRequest {

    /**
     * The snippet object containing playlist metadata.
     */
    private Snippet snippet;

    /**
     * The status object containing privacy settings.
     */
    private Status status;

    /**
     * Contains playlist metadata like title and description.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Snippet {

        /**
         * The title of the playlist.
         */
        private String title;

        /**
         * The description of the playlist.
         */
        private String description;
    }

    /**
     * Contains playlist privacy settings.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Status {

        /**
         * The privacy status of the playlist.
         *
         * <p>Valid values: "public", "private", "unlisted"
         */
        private String privacyStatus;
    }
}