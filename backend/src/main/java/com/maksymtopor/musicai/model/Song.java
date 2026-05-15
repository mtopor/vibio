package com.maksymtopor.musicai.model;

import jakarta.validation.constraints.NotBlank;

public record Song(
        @NotBlank(message = "Song title is required") String title,
        @NotBlank(message = "Artist name is required") String artist
) {}
