package com.maksymtopor.musicai.model.groq;

import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Response object from Groq AI API.
 *
 * <p>Represents the response received from Groq's completion endpoint.
 * Typically contains one or more completion choices with AI-generated content.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
public class GroqResponse {

    /**
     * List of completion choices returned by the API.
     *
     * <p>Usually contains a single choice with the AI's response.
     */
    private List<Choice> choices;

    /**
     * Represents a single completion choice.
     */
    @Data
    @NoArgsConstructor
    public static class Choice {
        /**
         * The message containing the AI-generated content.
         */
        private Message message;
    }

    /**
     * Represents the message content in a choice.
     */
    @Data
    @NoArgsConstructor
    public static class Message {
        /**
         * The AI-generated text content.
         */
        private String content;
    }
}