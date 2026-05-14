package com.maksymtopor.musicai.security;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.oauth2.client.AuthorizedClientServiceOAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.InMemoryOAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProvider;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientProviderBuilder;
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
 *   <li>Enables OAuth 2.0 login with Spotify</li>
 *   <li>Configures CORS to allow frontend requests</li>
 *   <li>Defines public and protected endpoints</li>
 *   <li>Manages OAuth2 authorized client storage</li>
 * </ul>
 *
 * <p>Public endpoints (no authentication required):
 * <ul>
 *   <li>/api/recommendations - AI music recommendations</li>
 *   <li>/api/auth/** - Authentication status</li>
 *   <li>/login/** - OAuth login endpoints</li>
 *   <li>/oauth2/** - OAuth callback endpoints</li>
 * </ul>
 *
 * <p>Protected endpoints (authentication required):
 * <ul>
 *   <li>/api/playlists - Creating Spotify playlists</li>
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
     * Configures the security filter chain with Spotify OAuth 2.0 login and CORS support.
     *
     * <p>Security configuration:
     * <ul>
     *   <li>CORS enabled for frontend communication (origin locked to APP_FRONTEND_URL)</li>
     *   <li>CSRF disabled — session cookie is same-site and CORS restricts cross-origin requests</li>
     *   <li>Public endpoints for recommendations and auth status</li>
     *   <li>Protected endpoints require Spotify OAuth2 authentication</li>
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

                // Return 401 for unauthenticated API requests instead of redirecting to OAuth
                .exceptionHandling(ex -> ex
                        .defaultAuthenticationEntryPointFor(
                                (request, response, authException) ->
                                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized"),
                                request -> request.getRequestURI().startsWith("/api/")
                        )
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
     */
    @Bean
    public OAuth2AuthorizedClientService authorizedClientService(
            ClientRegistrationRepository clientRegistrationRepository) {
        return new InMemoryOAuth2AuthorizedClientService(clientRegistrationRepository);
    }

    /**
     * Creates an OAuth2 authorized client manager that supports automatic token refresh.
     * Uses the service-based manager so it works outside of a servlet request context.
     */
    @Bean
    public OAuth2AuthorizedClientManager authorizedClientManager(
            ClientRegistrationRepository clientRegistrationRepository,
            OAuth2AuthorizedClientService authorizedClientService) {

        OAuth2AuthorizedClientProvider provider = OAuth2AuthorizedClientProviderBuilder.builder()
                .authorizationCode()
                .refreshToken()
                .build();

        AuthorizedClientServiceOAuth2AuthorizedClientManager manager =
                new AuthorizedClientServiceOAuth2AuthorizedClientManager(
                        clientRegistrationRepository, authorizedClientService);
        manager.setAuthorizedClientProvider(provider);

        return manager;
    }
}