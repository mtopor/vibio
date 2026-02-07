package com.maksymtopor.musicai.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Global exception handler for all REST controllers.
 *
 * <p>Provides centralized exception handling across the application,
 * converting exceptions into consistent JSON error responses.
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    // Error messages
    private static final String MSG_VALIDATION_FAILED = "Validation failed";
    private static final String MSG_NOT_AUTHENTICATED = "Authentication required";
    private static final String MSG_INVALID_INPUT = "Invalid input";
    private static final String MSG_RECOMMENDATION_FAILED = "Failed to generate recommendations";
    private static final String MSG_PLAYLIST_FAILED = "Failed to create playlist";
    private static final String MSG_YOUTUBE_API_FAILED = "YouTube API error";
    private static final String MSG_GROQ_API_FAILED = "AI service error";
    private static final String MSG_INTERNAL_ERROR = "Internal server error";

    /**
     * Handles Bean Validation exceptions from @Valid annotations.
     *
     * @param ex the validation exception
     * @return 400 Bad Request with field-level error details
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(
            MethodArgumentNotValidException ex) {

        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        log.warn("Validation failed: {}", errors);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                MSG_VALIDATION_FAILED,
                errors
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles IllegalArgumentException for invalid input.
     *
     * @param ex the illegal argument exception
     * @return 400 Bad Request with error message
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgumentException(
            IllegalArgumentException ex) {

        log.warn("Invalid argument: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                MSG_INVALID_INPUT,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles IllegalStateException for authentication/state issues.
     *
     * @param ex the illegal state exception
     * @return 401 Unauthorized with error message
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> handleIllegalStateException(
            IllegalStateException ex) {

        log.error("Invalid state: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                MSG_NOT_AUTHENTICATED,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(errorResponse);
    }

    /**
     * Handles YouTube channel requirement errors with helpful message.
     *
     * @param ex the YouTube channel required exception
     * @return 400 Bad Request with instructions for creating a channel
     */
    @ExceptionHandler(YouTubeChannelRequiredException.class)
    public ResponseEntity<ErrorResponse> handleYouTubeChannelRequiredException(
            YouTubeChannelRequiredException ex) {

        log.warn("YouTube channel required: {}", ex.getMessage());

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_REQUEST.value(),
                ex.getMessage(),
                Map.of("action", "Create a YouTube channel at https://www.youtube.com")
        );

        return ResponseEntity.badRequest().body(errorResponse);
    }

    /**
     * Handles recommendation service failures.
     *
     * @param ex the recommendation exception
     * @return 500 Internal Server Error with error details
     */
    @ExceptionHandler(RecommendationException.class)
    public ResponseEntity<ErrorResponse> handleRecommendationException(
            RecommendationException ex) {

        log.error("Recommendation failed: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                MSG_RECOMMENDATION_FAILED,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Handles playlist service failures.
     *
     * @param ex the playlist exception
     * @return 500 Internal Server Error with error details
     */
    @ExceptionHandler(PlaylistException.class)
    public ResponseEntity<ErrorResponse> handlePlaylistException(
            PlaylistException ex) {

        log.error("Playlist operation failed: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                MSG_PLAYLIST_FAILED,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }

    /**
     * Handles YouTube API failures.
     *
     * @param ex the YouTube API exception
     * @return 502 Bad Gateway with error details
     */
    @ExceptionHandler(YouTubeApiException.class)
    public ResponseEntity<ErrorResponse> handleYouTubeApiException(
            YouTubeApiException ex) {

        log.error("YouTube API error: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_GATEWAY.value(),
                MSG_YOUTUBE_API_FAILED,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(errorResponse);
    }

    /**
     * Handles Groq AI API failures.
     *
     * @param ex the Groq API exception
     * @return 502 Bad Gateway with error details
     */
    @ExceptionHandler(GroqApiException.class)
    public ResponseEntity<ErrorResponse> handleGroqApiException(
            GroqApiException ex) {

        log.error("Groq API error: {}", ex.getMessage(), ex);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.BAD_GATEWAY.value(),
                MSG_GROQ_API_FAILED,
                Map.of("error", ex.getMessage())
        );

        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(errorResponse);
    }

    /**
     * Handles all other uncaught RuntimeExceptions.
     *
     * @param ex the runtime exception
     * @return 500 Internal Server Error with error message
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleRuntimeException(
            RuntimeException ex) {

        log.error("Unexpected runtime exception", ex);

        ErrorResponse errorResponse = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                MSG_INTERNAL_ERROR,
                Map.of("error", ex.getMessage() != null ? ex.getMessage() : "Unknown error")
        );

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}