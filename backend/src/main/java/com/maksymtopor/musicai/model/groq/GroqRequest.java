package com.maksymtopor.musicai.model.groq;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Request object for Groq AI API calls.
 *
 * <p>Represents the payload sent to Groq's completion endpoint.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroqRequest {

    /**
     * The model to use for completion (e.g., "llama-3.1-70b-versatile").
     */
    private String model;

    /**
     * The list of messages forming the conversation context.
     */
    private List<GroqMessage> messages;

    /**
     * Sampling temperature (0.0 to 1.0).
     *
     * <p>Lower values (e.g., 0.2) make output more focused and deterministic.
     * Higher values (e.g., 0.8) make output more creative and varied.
     */
    private Double temperature;
}