package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RecommendationRequest {

    @NotBlank(message = "Prompt cannot be empty")
    @Size(min = 5, max = 500, message = "Prompt must be between 5 and 500 characters")
    private String prompt;
}
