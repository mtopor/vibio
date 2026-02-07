package com.maksymtopor.musicai.exception;

/**
 * Exception thrown when playlist operations fail.
 *
 * <p>This service-layer exception is thrown when:
 * <ul>
 *   <li>Playlist creation fails</li>
 *   <li>Video addition fails</li>
 *   <li>Request validation fails</li>
 *   <li>Business logic constraints are violated</li>
 * </ul>
 *
 * <p>This is a runtime exception as playlist operation failures are typically
 * unrecoverable within the current request context and should bubble up
 * to be handled by the global exception handler.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
public class PlaylistException extends RuntimeException {

    /**
     * Constructs a new playlist exception with the specified detail message.
     *
     * @param message the detail message explaining the failure
     */
    public PlaylistException(String message) {
        super(message);
    }

    /**
     * Constructs a new playlist exception with the specified detail message and cause.
     *
     * <p>This constructor is typically used when wrapping lower-level exceptions
     * from the YouTube client or other dependencies.
     *
     * @param message the detail message explaining the failure
     * @param cause the underlying cause of the failure
     */
    public PlaylistException(String message, Throwable cause) {
        super(message, cause);
    }
}