package com.maksymtopor.musicai.exception;

/**
 * Exception thrown when music recommendation operations fail.
 *
 * <p>This service-layer exception is thrown when:
 * <ul>
 *   <li>The AI service returns no recommendations</li>
 *   <li>Recommendation validation fails</li>
 *   <li>Business logic constraints are violated</li>
 * </ul>
 *
 * <p>This is a runtime exception as recommendation failures are typically
 * unrecoverable within the current request context and should bubble up
 * to be handled by the global exception handler.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
public class RecommendationException extends RuntimeException {

    /**
     * Constructs a new recommendation exception with the specified detail message.
     *
     * @param message the detail message explaining the failure
     */
    public RecommendationException(String message) {
        super(message);
    }

    /**
     * Constructs a new recommendation exception with the specified detail message and cause.
     *
     * <p>This constructor is typically used when wrapping lower-level exceptions
     * from the Groq client or other dependencies.
     *
     * @param message the detail message explaining the failure
     * @param cause the underlying cause of the failure
     */
    public RecommendationException(String message, Throwable cause) {
        super(message, cause);
    }
}