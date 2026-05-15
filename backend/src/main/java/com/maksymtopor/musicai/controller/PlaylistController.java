package com.maksymtopor.musicai.controller;

import com.maksymtopor.musicai.model.PlaylistRequest;
import com.maksymtopor.musicai.model.PlaylistResponse;
import com.maksymtopor.musicai.service.PlaylistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import com.maksymtopor.musicai.exception.NotAuthenticatedException;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/playlists")
@RequiredArgsConstructor
@Slf4j
public class PlaylistController {

    private final PlaylistService playlistService;
    private final OAuth2AuthorizedClientManager authorizedClientManager;

    @PostMapping
    public ResponseEntity<PlaylistResponse> createPlaylist(
            @Valid @RequestBody PlaylistRequest request,
            OAuth2AuthenticationToken authentication) {

        String accessToken = getAccessToken(authentication);
        String userId = authentication.getName();

        log.info("Creating playlist for Spotify user '{}'", userId);
        PlaylistResponse response = playlistService.createPlaylist(request, userId, accessToken);
        return ResponseEntity.ok(response);
    }

    private String getAccessToken(OAuth2AuthenticationToken authentication) {
        if (authentication == null) {
            throw new NotAuthenticatedException("Authentication required");
        }

        OAuth2AuthorizeRequest authorizeRequest = OAuth2AuthorizeRequest
                .withClientRegistrationId(authentication.getAuthorizedClientRegistrationId())
                .principal(authentication)
                .build();

        OAuth2AuthorizedClient client = authorizedClientManager.authorize(authorizeRequest);

        if (client == null || client.getAccessToken() == null) {
            throw new NotAuthenticatedException("Spotify session expired — please log in again");
        }

        return client.getAccessToken().getTokenValue();
    }
}
