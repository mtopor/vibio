package com.maksymtopor.musicai.model.youtube;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response object from YouTube video search.
 *
 * <p>Returned by YouTube Data API v3 search.list endpoint.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class YouTubeSearchResponse {

    /**
     * List of search result items.
     */
    private List<Item> items;

    /**
     * Represents a single search result item.
     */
    @Data
    @NoArgsConstructor
    public static class Item {

        /**
         * The ID object containing the video ID.
         */
        private Id id;
    }

    /**
     * Contains resource identification information.
     */
    @Data
    @NoArgsConstructor
    public static class Id {

        /**
         * The YouTube video ID.
         */
        private String videoId;
    }
}