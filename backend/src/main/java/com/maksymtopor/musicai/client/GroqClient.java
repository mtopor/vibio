package com.maksymtopor.musicai.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.maksymtopor.musicai.config.WebClientConfig;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.model.groq.GroqMessage;
import com.maksymtopor.musicai.model.groq.GroqRequest;
import com.maksymtopor.musicai.model.groq.GroqResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class GroqClient {

    private final WebClient groqWebClient;
    private final ObjectMapper objectMapper;

    @Value("${groq.model}")
    private String model;

    public List<Song> getSongRecommendation(String userPrompt) {
        log.info("Requesting recommendations for prompt: {}", userPrompt);

        GroqMessage systemMessage = new GroqMessage(
                "system",
                "You are a music recommendation expert. Return ONLY a JSON array of 10 songs. " +
                        "Format: [{\"title\":\"Song Name\",\"artist\":\"Artist Name\"}]. " +
                        "No explanations, no markdown, just the JSON array."
        );

        GroqMessage userMessage = new GroqMessage("user", userPrompt);

        GroqRequest request = new GroqRequest(
                model,
                List.of(systemMessage, userMessage),
                0.7
        );

        GroqResponse response = groqWebClient
                .post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GroqResponse.class)
                .block();

        String jsonContent = response.getChoices().get(0).getMessage().getContent();
        log.debug("Received JSON from Groq: {}", jsonContent);

        try {
            List<Song> songs = objectMapper.readValue(jsonContent, new TypeReference<List<Song>>() {
            });
            return songs;
        } catch (Exception e) {
            log.error("Failed to parse Groq response" , e);
            throw new RuntimeException("Could not prase AI response", e);
        }
    }
}
