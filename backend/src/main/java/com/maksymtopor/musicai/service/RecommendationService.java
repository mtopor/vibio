package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.GroqClient;
import com.maksymtopor.musicai.exception.GroqApiException;
import com.maksymtopor.musicai.exception.RecommendationException;
import com.maksymtopor.musicai.model.Song;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for generating AI-powered music recommendations.
 *
 * <p>This service orchestrates the recommendation flow:
 * <ol>
 *   <li>Validates user input</li>
 *   <li>Calls Groq AI API via {@link GroqClient}</li>
 *   <li>Validates AI response</li>
 *   <li>Returns structured song recommendations</li>
 * </ol>
 *
 * <p>The service acts as a facade over the Groq client, providing
 * additional validation and business logic while maintaining clean
 * separation of concerns.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    // Error messages
    private static final String ERR_NULL_PROMPT = "Recommendation prompt cannot be null";
    private static final String ERR_EMPTY_PROMPT = "Recommendation prompt cannot be empty";
    private static final String ERR_NO_RECOMMENDATIONS = "AI service returned no recommendations";
    private static final String ERR_RECOMMENDATION_FAILED = "Failed to generate recommendations";

    // Validation constraints
    private static final int MIN_PROMPT_LENGTH = 3;
    private static final int MAX_PROMPT_LENGTH = 500;

    private final GroqClient groqClient;

    /**
     * Generates music recommendations based on user prompt.
     *
     * <p>Sends the prompt to Groq AI and returns a list of recommended songs.
     * The AI is instructed to return songs with title and artist information
     * in a structured format.
     *
     * <p>Example prompts:
     * <ul>
     *   <li>"upbeat workout songs"</li>
     *   <li>"chill jazz for studying"</li>
     *   <li>"90s hip-hop party mix"</li>
     * </ul>
     *
     * @param prompt the user's music request describing desired mood, genre, or context
     * @return list of recommended songs (typically 10 songs)
     * @throws IllegalArgumentException if prompt is null, empty, or invalid
     * @throws RecommendationException if recommendation generation fails
     */
    public List<Song> getRecommendations(String prompt) {
        // Validate input at service boundary
        validatePrompt(prompt);

        log.info("Requesting recommendations for prompt: '{}'", prompt.trim());

        try {
            // Delegate to Groq client (updated method name to match GroqClient)
            List<Song> songs = groqClient.getSongRecommendations(prompt);

            // GroqClient now throws exception if empty, but defensive check doesn't hurt
            if (songs == null || songs.isEmpty()) {
                log.error("Groq client returned null or empty list despite validation");
                throw new RecommendationException(ERR_NO_RECOMMENDATIONS);
            }

            log.info("Successfully generated {} song recommendations", songs.size());
            return songs;

        } catch (GroqApiException e) {
            // Wrap Groq-specific exception in service-layer exception
            log.error("Groq API failed for prompt: '{}'", prompt.trim(), e);
            throw new RecommendationException(ERR_RECOMMENDATION_FAILED, e);
        }
    }

    /**
     * Validates the recommendation prompt meets requirements.
     *
     * <p>Checks for:
     * <ul>
     *   <li>Non-null value</li>
     *   <li>Non-empty after trimming</li>
     *   <li>Minimum length of {@value #MIN_PROMPT_LENGTH} characters</li>
     *   <li>Maximum length of {@value #MAX_PROMPT_LENGTH} characters</li>
     * </ul>
     *
     * @param prompt the user's recommendation request
     * @throws IllegalArgumentException if prompt is invalid
     */
    private void validatePrompt(String prompt) {
        if (prompt == null) {
            throw new IllegalArgumentException(ERR_NULL_PROMPT);
        }

        String trimmed = prompt.trim();

        if (trimmed.isEmpty()) {
            throw new IllegalArgumentException(ERR_EMPTY_PROMPT);
        }

        if (trimmed.length() < MIN_PROMPT_LENGTH) {
            throw new IllegalArgumentException(
                    "Prompt too short (minimum " + MIN_PROMPT_LENGTH + " characters)"
            );
        }

        if (trimmed.length() > MAX_PROMPT_LENGTH) {
            throw new IllegalArgumentException(
                    "Prompt too long (maximum " + MAX_PROMPT_LENGTH + " characters)"
            );
        }
    }
}