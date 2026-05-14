package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.GroqClient;
import com.maksymtopor.musicai.exception.GroqApiException;
import com.maksymtopor.musicai.exception.RecommendationException;
import com.maksymtopor.musicai.model.RecommendationRequest;
import com.maksymtopor.musicai.model.Song;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RecommendationService {

    private final GroqClient groqClient;

    public List<Song> getRecommendations(RecommendationRequest request) {
        log.info("Requesting recommendations: prompt='{}', size={}, excluded={}, locked={}",
                request.getPrompt().trim(),
                request.getSize(),
                request.getExcludedArtists().size(),
                request.getLockedSongs().size());

        try {
            List<String> excluded = request.getExcludedArtists().stream()
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .toList();

            List<Song> songs = groqClient.getSongRecommendations(
                    request.getPrompt(),
                    request.getSize(),
                    excluded,
                    request.getLockedSongs(),
                    request.getDislikedSongs()
            );

            log.info("Generated {} new songs", songs.size());
            return songs;

        } catch (GroqApiException e) {
            log.error("Groq API failed for prompt: '{}'", request.getPrompt().trim(), e);
            throw new RecommendationException("Failed to generate recommendations", e);
        }
    }
}
