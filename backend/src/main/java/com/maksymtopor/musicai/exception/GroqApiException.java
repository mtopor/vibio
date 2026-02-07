package com.maksymtopor.musicai.exception;

/**
 * Exception thrown when Groq AI API operations fail.
 *
 * <p>This exception is thrown when:
 * <ul>
 *   <li>The Groq API returns an error response</li>
 *   <li>The API returns null or empty responses</li>
 *   <li>JSON parsing of the AI response fails</li>
 *   <li>Network connectivity issues occur</li>
 *   <li>Rate limits are exceeded</li>
 * </ul>
 *
 * <p>This is a runtime exception as Groq API failures are typically
 * unrecoverable within the current request context and should bubble up
 * to be handled by the global exception handler.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
public class GroqApiException extends RuntimeException {

    /**
     * Constructs a new Groq API exception with the specified detail message.
     *
     * @param message the detail message explaining the failure
     */
    public GroqApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new Groq API exception with the specified detail message and cause.
     *
     * <p>This constructor is typically used when wrapping lower-level exceptions
     * such as JSON parsing errors or network failures.
     *
     * @param message the detail message explaining the failure
     * @param cause the underlying cause of the failure
     */
    public GroqApiException(String message, Throwable cause) {
        super(message, cause);
    }
}