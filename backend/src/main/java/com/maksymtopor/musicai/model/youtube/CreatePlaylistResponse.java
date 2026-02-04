package com.maksymtopor.musicai.model.youtube;

import lombok.Data;

@Data
public class CreatePlaylistResponse {
    private String id;
    private Snippet snippet;

    @Data
    public static class Snippet {
        private String title;
    }
}