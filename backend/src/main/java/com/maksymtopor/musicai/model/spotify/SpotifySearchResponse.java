package com.maksymtopor.musicai.model.spotify;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class SpotifySearchResponse {

    private Tracks tracks;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Tracks {
        private List<Item> items;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Item {
        private String uri;
    }
}
