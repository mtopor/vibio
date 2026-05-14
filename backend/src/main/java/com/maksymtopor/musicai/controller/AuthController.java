package com.maksymtopor.musicai.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@Slf4j
public class AuthController {

    @GetMapping("/status")
    public Map<String, Object> getAuthStatus(@AuthenticationPrincipal OAuth2User principal) {
        Map<String, Object> response = new HashMap<>();

        if (principal != null) {
            // Spotify uses display_name; getName() returns the Spotify user ID (user-name-attribute: id)
            String displayName = principal.getAttribute("display_name");
            String userId = principal.getName();

            response.put("authenticated", true);
            response.put("username", displayName != null ? displayName : userId);
            response.put("userId", userId);

            log.info("Auth status check — user: {}", displayName);
        } else {
            response.put("authenticated", false);
        }

        return response;
    }

}
