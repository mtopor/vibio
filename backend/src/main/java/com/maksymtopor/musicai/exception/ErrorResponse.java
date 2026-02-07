package com.maksymtopor.musicai.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Standard error response structure for all API errors.
 *
 * <p>Provides consistent error format across the application with:
 * <ul>
 *   <li>Timestamp of when the error occurred</li>
 *   <li>HTTP status code</li>
 *   <li>Human-readable error message</li>
 *   <li>Optional field-specific validation errors</li>
 * </ul>
 *
 * <p>Example JSON response:
 * <pre>
 * {
 *   "timestamp": "2024-02-06T10:30:00",
 *   "status": 400,
 *   "message": "Validation failed",
 *   "errors": {
 *     "prompt": "must not be blank",
 *     "playlistName": "must not be empty"
 *   }
 * }
 * </pre>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorResponse {

    /**
     * The timestamp when the error occurred.
     */
    private LocalDateTime timestamp;

    /**
     * The HTTP status code (e.g., 400, 401, 500).
     */
    private int status;

    /**
     * A human-readable error message describing what went wrong.
     */
    private String message;

    /**
     * Optional map of field-specific errors.
     *
     * <p>Used for validation errors where multiple fields may be invalid.
     * For example: {"email": "must be valid", "age": "must be positive"}
     *
     * <p>This field is excluded from JSON if null due to @JsonInclude.
     */
    private Map<String, String> errors;
}