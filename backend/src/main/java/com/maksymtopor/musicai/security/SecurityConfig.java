package com.maksymtopor.musicai.security;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Security configuration for OAuth 2.0 authentication and CORS.
 *
 * <p>This configuration:
 * <ul>
 *   <li>Enables OAuth 2.0 login with Google for YouTube API access</li>
 *   <li>Configures CORS to allow frontend requests</li>
 *   <li>Defines public and protected endpoints</li>
 *   <li>Manages OAuth2 authorized client storage</li>
 * </ul>
 *
 * <p>Public endpoints (no authentication required):
 * <ul>
 *   <li>/api/recommendations - AI music recommendations</li>
 *   <li>/api/auth/** - Authentication status and callbacks</li>
 *   <li>/login/** - OAuth login endpoints</li>
 *   <li>/oauth2/** - OAuth callback endpoints</li>
 * </ul>
 *
 * <p>Protected endpoints (authentication required):
 * <ul>
 *   <li>/api/playlists - Creating YouTube playlists</li>
 * </ul>
 *
 * @author Maksym Topor
 * @since 1.0.0
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // Endpoint patterns
    private static final String PATTERN_RECOMMENDATIONS = "/api/recommendations";
    private static final String PATTERN_AUTH = "/api/auth/**";
    private static final String PATTERN_LOGIN = "/login/**";
    private static final String PATTERN_OAUTH2 = "/oauth2/**";
    private static final String PATTERN_ALL = "/**";

    // HTTP methods
    private static final String METHOD_GET = "GET";
    private static final String METHOD_POST = "POST";
    private static final String METHOD_PUT = "PUT";
    private static final String METHOD_DELETE = "DELETE";
    private static final String METHOD_OPTIONS = "OPTIONS";

    // Headers
    private static final String HEADER_ALL = "*";

    // Cookies
    private static final String COOKIE_JSESSIONID = "JSESSIONID";

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    /**
     * Configures the security filter chain with OAuth 2.0 login and CORS support.
     *
     * <p>Security configuration:
     * <ul>
     *   <li>CORS enabled for frontend communication</li>
     *   <li>CSRF disabled (using token-based auth)</li>
     *   <li>Public endpoints for recommendations and auth</li>
     *   <li>Protected endpoints require OAuth2 authentication</li>
     *   <li>Custom success handler for OAuth login</li>
     *   <li>Logout redirects to frontend with session cleanup</li>
     * </ul>
     *
     * @param http the HttpSecurity to configure
     * @return the configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Enable CORS with custom configuration
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                // Disable CSRF (using JWT/OAuth tokens instead)
                .csrf(csrf -> csrf.disable())

                // Configure endpoint authorization
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PATTERN_RECOMMENDATIONS).permitAll()
                        .requestMatchers(PATTERN_AUTH).permitAll()
                        .requestMatchers(PATTERN_LOGIN).permitAll()
                        .requestMatchers(PATTERN_OAUTH2).permitAll()
                        .anyRequest().authenticated()
                )

                // Configure OAuth2 login
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2LoginSuccessHandler)
                )

                // Configure logout
                .logout(logout -> logout
                        .logoutSuccessUrl(frontendUrl)
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies(COOKIE_JSESSIONID)
                );

        return http.build();
    }

    /**
     * Configures CORS to allow requests from the frontend application.
     *
     * <p>CORS settings:
     * <ul>
     *   <li>Allowed origins: Frontend URL from configuration</li>
     *   <li>Allowed methods: GET, POST, PUT, DELETE, OPTIONS</li>
     *   <li>Allowed headers: All (*)</li>
     *   <li>Credentials: Enabled (for cookies/auth headers)</li>
     * </ul>
     *
     * @return the CORS configuration source
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // Allow frontend origin
        configuration.setAllowedOrigins(Collections.singletonList(frontendUrl));

        // Allow standard HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
                METHOD_GET,
                METHOD_POST,
                METHOD_PUT,
                METHOD_DELETE,
                METHOD_OPTIONS
        ));

        // Allow all headers
        configuration.setAllowedHeaders(Collections.singletonList(HEADER_ALL));

        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);

        // Apply CORS configuration to all endpoints
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(PATTERN_ALL, configuration);

        return source;
    }

    /**
     * Creates an in-memory service for storing OAuth 2.0 authorized client information.
     *
     * <p>This service stores OAuth2 access tokens and refresh tokens in memory.
     * For production environments with multiple instances, consider using a
     * database-backed implementation like JdbcOAuth2AuthorizedClientService.
     *
     * @param clientRegistrationRepository the client registration repository
     * @return the OAuth2AuthorizedClientService for managing authorized clients
     */
    @Bean
    public OAuth2AuthorizedClientService authorizedClientService(
            ClientRegistrationRepository clientRegistrationRepository) {
        return new InMemoryOAuth2AuthorizedClientService(clientRegistrationRepository);
    }
}