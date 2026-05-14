package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.RecommendationRequest;
import com.maksymtopor.musicai.model.RecommendationResponse;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.service.RecommendationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
@RequiredArgsConstructor
@Slf4j
public class RecommendationController {

    private final RecommendationService recommendationService;

    @PostMapping
    public ResponseEntity<RecommendationResponse> getRecommendations(
            @Valid @RequestBody RecommendationRequest request) {

        log.info("Received recommendation request: '{}'", request.getPrompt());
        List<Song> songs = recommendationService.getRecommendations(request);
        log.info("Returning {} songs", songs.size());

        return ResponseEntity.ok(new RecommendationResponse(songs));
    }
}
