package com.maksymtopor.musicai.model.youtube;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AddVideoRequest {
    private Snippet snippet;

    @Data
    @AllArgsConstructor
    public static class Snippet {
        private String playlistId;
        private ResourceId resourceId;

        @Data
        @AllArgsConstructor
        public static class ResourceId {
            private String kind;
            private String videoId;
        }
    }
}