package com.maksymtopor.musicai.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response object for music recommendations.
 *
 * <p>Contains a list of AI-generated song recommendations based on
 * the user's prompt.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationResponse {

    /**
     * The list of recommended songs.
     *
     * <p>Typically contains 10 songs with title and artist information.
     */
    private List<Song> songs;
}