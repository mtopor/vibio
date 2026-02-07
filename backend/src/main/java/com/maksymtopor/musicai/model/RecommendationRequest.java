package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request object for music recommendations.
 *
 * <p>Contains a natural language prompt describing the desired music
 * characteristics (mood, genre, activity, etc.).
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class RecommendationRequest {

    /**
     * The user's music recommendation prompt.
     *
     * <p>Examples: "upbeat workout songs", "chill jazz for studying",
     * "90s hip-hop party mix"
     *
     * <p>Must be between 5 and 500 characters.
     */
    @NotBlank(message = "Prompt cannot be empty")
    @Size(min = 5, max = 500, message = "Prompt must be between 5 and 500 characters")
    private String prompt;
}