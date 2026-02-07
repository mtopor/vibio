package com.maksymtopor.musicai.exception;

/**
 * Exception thrown when YouTube Data API operations fail.
 *
 * <p>This exception is thrown when:
 * <ul>
 *   <li>The YouTube API returns an error response</li>
 *   <li>Video search fails or returns no results</li>
 *   <li>Playlist creation or modification fails</li>
 *   <li>API authentication issues occur</li>
 *   <li>Network connectivity problems arise</li>
 * </ul>
 *
 * <p>This is a runtime exception as YouTube API failures are typically
 * unrecoverable within the current request context and should bubble up
 * to be handled by the global exception handler.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
public class YouTubeApiException extends RuntimeException {

    /**
     * Constructs a new YouTube API exception with the specified detail message.
     *
     * @param message the detail message explaining the failure
     */
    public YouTubeApiException(String message) {
        super(message);
    }

    /**
     * Constructs a new YouTube API exception with the specified detail message and cause.
     *
     * <p>This constructor is typically used when wrapping lower-level exceptions
     * such as network errors or JSON parsing failures.
     *
     * @param message the detail message explaining the failure
     * @param cause the underlying cause of the failure
     */
    public YouTubeApiException(String message, Throwable cause) {
        super(message, cause);
    }
}