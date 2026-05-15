package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Data
@NoArgsConstructor
public class RecommendationRequest {

    @NotBlank(message = "Prompt cannot be empty")
    @Size(min = 5, max = 500, message = "Prompt must be between 5 and 500 characters")
    private String prompt;

    @Min(value = 1, message = "Size must be at least 1")
    @Max(value = 50, message = "Size cannot exceed 50")
    private int size = 15;

    private List<String> excludedArtists = new ArrayList<>();

    private List<Song> lockedSongs = new ArrayList<>();

    private List<Song> dislikedSongs = new ArrayList<>();
}
