package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.RecommendationRequest;
import com.maksymtopor.musicai.model.RecommendationResponse;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

//final static String API_VERSION = "v1";

@RestController
@RequestMapping("api/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping
    public RecommendationResponse getRecommendations(@Valid @RequestBody RecommendationRequest request) {
        log.info("received recommendation request {}", request.getPrompt());

        List<Song> songs = recommendationService.getRecommendations(request.getPrompt());

        return new RecommendationResponse(songs);
    }
}
