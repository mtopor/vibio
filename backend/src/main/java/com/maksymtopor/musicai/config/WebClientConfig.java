package com.maksymtopor.musicai.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import com.fasterxml.jackson.databind.ObjectMapper;

// Configuration class = "how to build the WebClient". in tests WebClient can be mocked
@Configuration // tells Spring to scan this class
public class WebClientConfig {

    @Value("${groq.api-url}")
    private String groqApiUrl;

    @Value("${groq.api-key}")
    private String groqApiKey;

    @Bean // tells Spring "create this object and manage it"
    public WebClient groqWebClient() { // Spring calls groqWebClient() once at startup. Returns the configured WebClient. Stores it in the Spring container with name "groqWebClient"
        return WebClient.builder()
                .baseUrl(this.groqApiUrl)
                .defaultHeader("Authorization", "Bearer " + this.groqApiKey)
                .defaultHeader("Content-Type", "application/json")
                .build();
    }

    @Bean
    public ObjectMapper objectMapper() {
        return new ObjectMapper();
    }

    @Value("${youtube.api-url}")
    private String youtubeApiUrl;

    @Bean
    public WebClient youtubeWebClient() {
        return WebClient.builder()
                .baseUrl(youtubeApiUrl)
                .build();
    }
}
