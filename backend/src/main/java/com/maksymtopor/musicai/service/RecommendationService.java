package com.maksymtopor.musicai.service;

import com.maksymtopor.musicai.client.GroqClient;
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

    public List<Song> getRecommendations(String prompt) {
        log.info("Requesting recommendations for prompt: {}", prompt);

        List<Song> songs = groqClient.getSongRecommendation(prompt);

        if (songs == null || songs.isEmpty()) {
            log.warn("Groq returned no recommendations for prompt: {}", prompt);
            throw new RuntimeException("AI service returned no recommendations");
        }

        log.info("Received {} song recommendations", songs.size());

        return songs;
    }
}