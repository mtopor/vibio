package com.maksymtopor.musicai.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maksymtopor.musicai.exception.GroqApiException;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.model.groq.GroqMessage;
import com.maksymtopor.musicai.model.groq.GroqRequest;
import com.maksymtopor.musicai.model.groq.GroqResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;

/**
 * Client for interacting with the Groq AI API to generate music recommendations.
 *
 * <p>This client sends user prompts to Groq's language model and receives
 * structured JSON responses containing song recommendations. The AI is instructed
 * to return a fixed number of songs in a specific format without additional commentary.
 *
 * <p>Key features:
 * <ul>
 *   <li>Input validation (length, null checks)</li>
 *   <li>Structured prompt engineering for consistent responses</li>
 *   <li>JSON parsing with error handling</li>
 *   <li>Comprehensive logging for debugging</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class GroqClient {

    // Groq API configuration
    private static final String ROLE_SYSTEM = "system";
    private static final String ROLE_USER = "user";
    private static final double DEFAULT_TEMPERATURE = 0.7;
    private static final int RECOMMENDED_SONG_COUNT = 10;

    // System prompt for AI instruction
    private static final String SYSTEM_PROMPT =
            "You are a music recommendation expert. Return ONLY a JSON array of %d songs. " +
                    "Format: [{\"title\":\"Song Name\",\"artist\":\"Artist Name\"}]. " +
                    "No explanations, no markdown, just the JSON array.";

    // Validation constraints
    private static final int MAX_PROMPT_LENGTH = 500;
    private static final int MIN_PROMPT_LENGTH = 3;

    // Error messages
    private static final String ERR_NULL_PROMPT = "User prompt cannot be null";
    private static final String ERR_EMPTY_PROMPT = "User prompt cannot be empty";
    private static final String ERR_PROMPT_TOO_SHORT = "Prompt must be at least " + MIN_PROMPT_LENGTH + " characters";
    private static final String ERR_PROMPT_TOO_LONG = "Prompt cannot exceed " + MAX_PROMPT_LENGTH + " characters";
    private static final String ERR_NO_RESPONSE = "Groq API returned null response";
    private static final String ERR_EMPTY_CONTENT = "Groq API returned empty content";
    private static final String ERR_NO_CHOICES = "Groq API returned no recommendation choices";
    private static final String ERR_EMPTY_SONG_LIST = "Groq API returned empty song list";
    private static final String ERR_PARSE_FAILED = "Failed to parse AI response into song list";

    private final WebClient groqWebClient;
    private final ObjectMapper objectMapper;

    @Value("${groq.model}")
    private String model;

    /**
     * Requests music recommendations from Groq AI based on user prompt.
     *
     * <p>This method:
     * <ol>
     *   <li>Validates the user prompt</li>
     *   <li>Constructs system and user messages</li>
     *   <li>Calls Groq API with configured parameters</li>
     *   <li>Parses JSON response into Song objects</li>
     * </ol>
     *
     * <p>The AI is instructed to return exactly {@value #RECOMMENDED_SONG_COUNT} songs
     * in a specific JSON format without additional commentary.
     *
     * @param userPrompt the user's music request (e.g., "upbeat workout songs")
     * @return list of recommended songs with title and artist
     * @throws IllegalArgumentException if prompt is invalid (null, empty, too short/long)
     * @throws GroqApiException if API call fails or response cannot be parsed
     */
    public List<Song> getSongRecommendations(String userPrompt) {
        // Validate input
        validatePrompt(userPrompt);
        log.info("Requesting recommendations for prompt: '{}'", userPrompt.trim());

        // Build request messages
        GroqMessage systemMessage = createSystemMessage();
        GroqMessage userMessage = createUserMessage(userPrompt);

        GroqRequest request = new GroqRequest(
                model,
                List.of(systemMessage, userMessage),
                DEFAULT_TEMPERATURE
        );

        // Call Groq API
        GroqResponse response = groqWebClient
                .post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GroqResponse.class)
                .block();

        // Validate response
        if (response == null) {
            log.error("Groq API returned null response");
            throw new GroqApiException(ERR_NO_RESPONSE);
        }

        if (response.getChoices() == null || response.getChoices().isEmpty()) {
            log.error("Groq API returned no choices");
            throw new GroqApiException(ERR_NO_CHOICES);
        }

        // Extract and parse JSON content
        String jsonContent = response.getChoices().get(0).getMessage().getContent();
        log.debug("Received JSON from Groq: {}", jsonContent);

        return parseJsonResponse(jsonContent);
    }

    /**
     * Validates the user prompt meets requirements.
     *
     * <p>Checks for:
     * <ul>
     *   <li>Non-null value</li>
     *   <li>Non-empty after trimming</li>
     *   <li>Minimum length of {@value #MIN_PROMPT_LENGTH} characters</li>
     *   <li>Maximum length of {@value #MAX_PROMPT_LENGTH} characters</li>
     * </ul>
     *
     * @param prompt the user's music request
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
            throw new IllegalArgumentException(ERR_PROMPT_TOO_SHORT);
        }

        if (trimmed.length() > MAX_PROMPT_LENGTH) {
            throw new IllegalArgumentException(ERR_PROMPT_TOO_LONG);
        }
    }

    /**
     * Creates the system instruction message for Groq AI.
     *
     * <p>The system message instructs the AI to:
     * <ul>
     *   <li>Act as a music recommendation expert</li>
     *   <li>Return exactly {@value #RECOMMENDED_SONG_COUNT} songs</li>
     *   <li>Use strict JSON format without markdown or explanations</li>
     * </ul>
     *
     * @return configured system message with formatting instructions
     */
    private GroqMessage createSystemMessage() {
        String formattedPrompt = String.format(SYSTEM_PROMPT, RECOMMENDED_SONG_COUNT);
        return new GroqMessage(ROLE_SYSTEM, formattedPrompt);
    }

    /**
     * Creates the user request message for Groq AI.
     *
     * <p>Trims whitespace from the prompt to ensure clean input to the AI.
     *
     * @param prompt the user's music request
     * @return user message containing the trimmed prompt
     */
    private GroqMessage createUserMessage(String prompt) {
        return new GroqMessage(ROLE_USER, prompt.trim());
    }

    /**
     * Parses Groq AI's JSON response into a list of songs.
     *
     * <p>Validates that:
     * <ul>
     *   <li>JSON content is not null or empty</li>
     *   <li>Parsing succeeds without Jackson exceptions</li>
     *   <li>Result contains at least one song</li>
     * </ul>
     *
     * @param jsonContent raw JSON string from Groq API
     * @return list of parsed songs
     * @throws GroqApiException if JSON parsing fails or content is invalid
     */
    private List<Song> parseJsonResponse(String jsonContent) {
        if (jsonContent == null || jsonContent.trim().isEmpty()) {
            throw new GroqApiException(ERR_EMPTY_CONTENT);
        }

        try {
            List<Song> songs = objectMapper.readValue(
                    jsonContent,
                    new TypeReference<List<Song>>() {}
            );

            if (songs == null || songs.isEmpty()) {
                throw new GroqApiException(ERR_EMPTY_SONG_LIST);
            }

            log.info("Successfully parsed {} songs from Groq response", songs.size());
            return songs;

        } catch (Exception e) {
            log.error("Failed to parse Groq response. Content: {}", jsonContent, e);
            throw new GroqApiException(ERR_PARSE_FAILED, e);
        }
    }
}