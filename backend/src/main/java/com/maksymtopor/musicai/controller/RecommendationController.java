package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.RecommendationRequest;
import com.maksymtopor.musicai.model.RecommendationResponse;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * REST controller for AI-powered music recommendations.
 *
 * <p>This controller provides endpoints for generating song recommendations
 * using Groq AI based on user prompts. No authentication is required for
 * recommendation requests.
 *
 * <p>Key features:
 * <ul>
 *   <li>AI-powered song generation via Groq API</li>
 *   <li>Request validation via Bean Validation</li>
 *   <li>Structured JSON responses with song lists</li>
 *   <li>No authentication required (public endpoint)</li>
 * </ul>
 *
 * <p>Base path: {@code /api/recommendations}
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    // Log messages
    private static final String LOG_RECEIVED_REQUEST = "Received recommendation request: '{}'";
    private static final String LOG_RETURNING_RECOMMENDATIONS = "Returning {} song recommendations";

    private final RecommendationService recommendationService;

    /**
     * Generates AI-powered music recommendations based on user prompt.
     *
     * <p>This endpoint accepts a natural language prompt describing the desired
     * music characteristics (mood, genre, activity, etc.) and returns a list of
     * recommended songs with title and artist information.
     *
     * <p>Example request:
     * <pre>
     * POST /api/recommendations
     * {
     *   "prompt": "upbeat workout songs for the gym"
     * }
     * </pre>
     *
     * <p>Example response:
     * <pre>
     * {
     *   "songs": [
     *     {"title": "Eye of the Tiger", "artist": "Survivor"},
     *     {"title": "Lose Yourself", "artist": "Eminem"},
     *     ...
     *   ]
     * }
     * </pre>
     *
     * <p>Common prompt patterns:
     * <ul>
     *   <li>Activity-based: "songs for studying", "workout playlist"</li>
     *   <li>Mood-based: "happy songs", "chill vibes", "sad songs"</li>
     *   <li>Genre-based: "90s hip-hop", "indie rock", "classic jazz"</li>
     *   <li>Context-based: "road trip music", "party playlist"</li>
     * </ul>
     *
     * @param request the recommendation request containing user prompt (validated)
     * @return response entity containing list of recommended songs
     * @throws IllegalArgumentException if prompt is invalid (handled by GlobalExceptionHandler)
     * @throws com.maksymtopor.musicai.exception.RecommendationException if AI service fails
     */
    @PostMapping
    public ResponseEntity<RecommendationResponse> getRecommendations(
            @Valid @RequestBody RecommendationRequest request) {

        String prompt = request.getPrompt();
        log.info(LOG_RECEIVED_REQUEST, prompt);

        // Delegate to service layer
        List<Song> songs = recommendationService.getRecommendations(prompt);

        // Build response
        RecommendationResponse response = new RecommendationResponse(songs);

        log.info(LOG_RETURNING_RECOMMENDATIONS, songs.size());
        return ResponseEntity.ok(response);
    }
}