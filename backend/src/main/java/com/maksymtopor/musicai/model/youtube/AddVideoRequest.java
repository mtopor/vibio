package com.maksymtopor.musicai.model.youtube;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request object for adding a video to a YouTube playlist.
 *
 * <p>Used with YouTube Data API v3 playlistItems.insert endpoint.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AddVideoRequest {

    /**
     * The snippet object containing playlist and video details.
     */
    private Snippet snippet;

    /**
     * Contains the playlist ID and video resource information.
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Snippet {

        /**
         * The ID of the playlist to add the video to.
         */
        private String playlistId;

        /**
         * The resource ID identifying the video to add.
         */
        private ResourceId resourceId;

        /**
         * Identifies a YouTube video resource.
         */
        @Data
        @NoArgsConstructor
        @AllArgsConstructor
        public static class ResourceId {

            /**
             * The resource type (typically "youtube#video").
             */
            private String kind;

            /**
             * The ID of the video to add.
             */
            private String videoId;
        }
    }
}