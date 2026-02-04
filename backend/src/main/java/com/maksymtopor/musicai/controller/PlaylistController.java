package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.PlaylistRequest;
import com.maksymtopor.musicai.model.PlaylistResponse;
import com.maksymtopor.musicai.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientService;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
@Slf4j
public class PlaylistController {

    private final PlaylistService playlistService;
    private final OAuth2AuthorizedClientService authorizedClientService;

    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(
            @Valid @RequestBody PlaylistRequest request,
            OAuth2AuthenticationToken authentication,
            @AuthenticationPrincipal OAuth2User user) {

        String username = user.getAttribute("name");
        log.info("Creating playlist for user: {}", username);
        log.info("Principal name: {}", authentication.getName());
        log.info("Registration ID: {}", authentication.getAuthorizedClientRegistrationId());

        // Use authentication.getName() instead of user.getName()
        OAuth2AuthorizedClient authorizedClient = authorizedClientService.loadAuthorizedClient(
                authentication.getAuthorizedClientRegistrationId(),
                authentication.getName()
        );

        if (authorizedClient == null) {
            log.error("❌ No authorized client found for user");
            log.error("Tried to load with registrationId: {}, principalName: {}",
                    authentication.getAuthorizedClientRegistrationId(),
                    authentication.getName());
            return ResponseEntity.status(401).build();
        }

        if (authorizedClient.getAccessToken() == null) {
            log.error("❌ No access token in authorized client");
            return ResponseEntity.status(401).build();
        }

        String accessToken = authorizedClient.getAccessToken().getTokenValue();
        log.info("✅ Access token retrieved, length: {}", accessToken.length());

        PlaylistResponse response = playlistService.createPlaylist(request, accessToken);

        return ResponseEntity.ok(response);
    }
}