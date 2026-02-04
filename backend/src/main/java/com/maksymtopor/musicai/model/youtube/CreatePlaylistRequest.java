package com.maksymtopor.musicai.model.youtube;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreatePlaylistRequest {
    private Snippet snippet;
    private Status status;

    @Data
    @AllArgsConstructor
    public static class Snippet {
        private String title;
        private String description;
    }

    @Data
    @AllArgsConstructor
    public static class Status {
        private String privacyStatus; // "public", "private", "unlisted"
    }
}