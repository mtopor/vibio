package com.maksymtopor.musicai.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import io.netty.channel.ChannelOption;
import io.netty.handler.timeout.ReadTimeoutHandler;
import io.netty.handler.timeout.WriteTimeoutHandler;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.reactive.ReactorClientHttpConnector;
import org.springframework.web.reactive.function.client.ExchangeStrategies;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.netty.http.client.HttpClient;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * Configuration for WebClient instances used to communicate with external APIs.
 * Configures connection timeouts, memory limits, and error handling strategies.
 */
@Configuration
@Slf4j
public class WebClientConfig {

    private static final int CONNECTION_TIMEOUT_MS = 5000;
    private static final int READ_TIMEOUT_SECONDS = 30;
    private static final int WRITE_TIMEOUT_SECONDS = 30;
    private static final int MAX_IN_MEMORY_SIZE = 16 * 1024 * 1024; // 16MB

    @Value("${groq.api-url}")
    private String groqApiUrl;

    @Value("${groq.api-key}")
    private String groqApiKey;

    @Value("${youtube.api-url}")
    private String youtubeApiUrl;

    /**
     * Creates a WebClient configured for Groq AI API requests.
     * Includes authentication header and appropriate timeouts for AI model inference.
     *
     * @return configured WebClient for Groq API
     * @throws IllegalArgumentException if groqApiUrl or groqApiKey is null or empty
     */
    @Bean
    public WebClient groqWebClient() {
        validateConfig(groqApiUrl, "groq.api-url");
        validateConfig(groqApiKey, "groq.api-key");

        log.info("Initializing Groq WebClient with base URL: {}", groqApiUrl);

        HttpClient httpClient = createHttpClient();

        return WebClient.builder()
                .baseUrl(groqApiUrl)
                .defaultHeader("Authorization", "Bearer " + groqApiKey)
                .defaultHeader("Content-Type", "application/json")
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .exchangeStrategies(createExchangeStrategies())
                .build();
    }

    /**
     * Creates a WebClient configured for YouTube Data API requests.
     * Does not include authentication as OAuth tokens are provided per-request.
     *
     * @return configured WebClient for YouTube API
     * @throws IllegalArgumentException if youtubeApiUrl is null or empty
     */
    @Bean
    public WebClient youtubeWebClient() {
        validateConfig(youtubeApiUrl, "youtube.api-url");

        log.info("Initializing YouTube WebClient with base URL: {}", youtubeApiUrl);

        HttpClient httpClient = createHttpClient();

        return WebClient.builder()
                .baseUrl(youtubeApiUrl)
                .clientConnector(new ReactorClientHttpConnector(httpClient))
                .exchangeStrategies(createExchangeStrategies())
                .build();
    }

    /**
     * Creates an ObjectMapper with sensible defaults for JSON serialization.
     * Configured to ignore unknown properties and handle dates properly.
     *
     * @return configured ObjectMapper
     */
    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();

        // Ignore unknown properties to handle API changes gracefully
        mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

        // Write dates as ISO-8601 strings, not timestamps
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);

        // Don't fail on empty beans
        mapper.disable(SerializationFeature.FAIL_ON_EMPTY_BEANS);

        return mapper;
    }

    /**
     * Creates an HttpClient with configured timeouts and connection settings.
     *
     * @return configured HttpClient
     */
    private HttpClient createHttpClient() {
        return HttpClient.create()
                .option(ChannelOption.CONNECT_TIMEOUT_MILLIS, CONNECTION_TIMEOUT_MS)
                .responseTimeout(Duration.ofSeconds(READ_TIMEOUT_SECONDS))
                .doOnConnected(conn -> conn
                        .addHandlerLast(new ReadTimeoutHandler(READ_TIMEOUT_SECONDS, TimeUnit.SECONDS))
                        .addHandlerLast(new WriteTimeoutHandler(WRITE_TIMEOUT_SECONDS, TimeUnit.SECONDS))
                );
    }

    /**
     * Creates exchange strategies with increased buffer size for large API responses.
     *
     * @return configured ExchangeStrategies
     */
    private ExchangeStrategies createExchangeStrategies() {
        return ExchangeStrategies.builder()
                .codecs(configurer -> configurer
                        .defaultCodecs()
                        .maxInMemorySize(MAX_IN_MEMORY_SIZE))
                .build();
    }

    /**
     * Validates that a configuration property is not null or empty.
     *
     * @param value the configuration value to validate
     * @param propertyName the name of the property for error messages
     * @throws IllegalArgumentException if value is null or empty
     */
    private void validateConfig(String value, String propertyName) {
        if (value == null || value.trim().isEmpty()) {
            String errorMsg = String.format(
                    "Configuration property '%s' is required but not set. " +
                            "Please check your application.yaml configuration.",
                    propertyName
            );
            log.error(errorMsg);
            throw new IllegalArgumentException(errorMsg);
        }
    }
}