package com.maksymtopor.musicai.client;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.maksymtopor.musicai.exception.GroqApiException;
import com.maksymtopor.musicai.model.Song;
import com.maksymtopor.musicai.model.groq.GroqMessage;
import com.maksymtopor.musicai.model.groq.GroqRequest;
import com.maksymtopor.musicai.model.groq.GroqResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
@Slf4j
public class GroqClient {

    private static final String ROLE_SYSTEM = "system";
    private static final String ROLE_USER = "user";
    private static final double DEFAULT_TEMPERATURE = 0.7;
    private static final int MAX_PROMPT_LENGTH = 500;
    private static final int MIN_PROMPT_LENGTH = 3;

    // Always fetch this many extra songs as a buffer to absorb banned-artist slippage and duplicates
    private static final int BUFFER_MIN = 4;
    private static final double BUFFER_RATIO = 0.35;

    private final WebClient groqWebClient;
    private final ObjectMapper objectMapper;

    @Value("${groq.model}")
    private String model;

    public List<Song> getSongRecommendations(
            String userPrompt,
            int size,
            List<String> excludedArtists,
            List<Song> lockedSongs,
            List<Song> dislikedSongs) {

        validatePrompt(userPrompt);

        int needed = size - lockedSongs.size();
        if (needed < 1) throw new IllegalArgumentException("All songs are locked — nothing to generate");

        Set<String> banned  = toLowerSet(excludedArtists);
        Set<String> context = toKeySet(lockedSongs);
        context.addAll(toKeySet(dislikedSongs)); // disliked songs are also filtered from results

        log.info("Requesting {} songs (needed={}, buffer={}) | banned={}, locked={}, disliked={}",
                needed + buffer(needed), needed, buffer(needed),
                excludedArtists.size(), lockedSongs.size(), dislikedSongs.size());

        // ── First attempt with buffer ──────────────────────────────────────
        List<Song> raw      = callGroq(needed + buffer(needed), userPrompt, excludedArtists, lockedSongs, dislikedSongs);
        List<Song> filtered = applyFilters(raw, banned, context);

        if (filtered.size() >= needed) {
            return filtered.subList(0, needed);
        }

        // ── Single retry for whatever is still missing ─────────────────────
        int missing = needed - filtered.size();
        log.warn("Buffer insufficient after filter ({}/{}) — retrying for {} more", filtered.size(), needed, missing);

        List<Song> alreadyHave = new ArrayList<>(lockedSongs);
        alreadyHave.addAll(filtered);
        Set<String> extendedContext = toKeySet(alreadyHave);
        extendedContext.addAll(toKeySet(dislikedSongs));

        List<Song> extra = callGroq(missing + buffer(missing), userPrompt, excludedArtists, alreadyHave, dislikedSongs);
        List<Song> filteredExtra = applyFilters(extra, banned, extendedContext);

        filtered.addAll(filteredExtra.stream().limit(missing).toList());

        if (filtered.size() < needed) {
            log.warn("Could only fill {}/{} songs after retry", filtered.size(), needed);
        }
        return filtered.stream().limit(needed).collect(Collectors.toList());
    }

    // ── Helpers ───────────────────────────────────────────────────────────

    private int buffer(int needed) {
        return Math.max(BUFFER_MIN, (int) Math.ceil(needed * BUFFER_RATIO));
    }

    private String songKey(Song s) {
        return s.getTitle().trim().toLowerCase() + "|" + s.getArtist().trim().toLowerCase();
    }

    private Set<String> toKeySet(List<Song> songs) {
        return songs.stream().map(this::songKey).collect(Collectors.toCollection(HashSet::new));
    }

    private Set<String> toLowerSet(List<String> items) {
        return items.stream().map(String::toLowerCase).collect(Collectors.toCollection(HashSet::new));
    }

    /** Remove banned artists, songs already in context, and within-batch duplicates. */
    private List<Song> applyFilters(List<Song> songs, Set<String> banned, Set<String> context) {
        Set<String> seen = new HashSet<>(context);
        return songs.stream()
                .filter(s -> !banned.contains(s.getArtist().trim().toLowerCase()))
                .filter(s -> seen.add(songKey(s)))   // add returns false if already present → deduplicates
                .collect(Collectors.toList());
    }

    private List<Song> callGroq(int count, String userPrompt, List<String> excludedArtists, List<Song> avoid, List<Song> disliked) {
        GroqRequest request = new GroqRequest(
                model,
                List.of(
                        new GroqMessage(ROLE_SYSTEM, buildSystemPrompt(count, excludedArtists, avoid, disliked)),
                        new GroqMessage(ROLE_USER, userPrompt.trim())
                ),
                DEFAULT_TEMPERATURE
        );

        GroqResponse response = groqWebClient
                .post()
                .bodyValue(request)
                .retrieve()
                .bodyToMono(GroqResponse.class)
                .block();

        if (response == null || response.getChoices() == null || response.getChoices().isEmpty()) {
            throw new GroqApiException("Groq API returned empty response");
        }

        String json = response.getChoices().get(0).getMessage().getContent();
        log.debug("Groq raw response: {}", json);
        return parseJsonResponse(json);
    }

    private String buildSystemPrompt(int count, List<String> excludedArtists, List<Song> avoid, List<Song> disliked) {
        StringBuilder sb = new StringBuilder("You are a music recommendation expert.\n\n");

        if (!excludedArtists.isEmpty()) {
            sb.append("BANNED ARTISTS — never suggest any song by these artists under any circumstances: ")
              .append(String.join(", ", excludedArtists)).append(".\n\n");
        }

        if (!disliked.isEmpty()) {
            String listed = disliked.stream()
                    .map(s -> "\"" + s.getTitle() + "\" by " + s.getArtist())
                    .collect(Collectors.joining(", "));
            sb.append("DISLIKED — the user explicitly rejected these songs. Do NOT suggest them or sonically similar tracks: ")
              .append(listed).append(".\n\n");
        }

        if (!avoid.isEmpty()) {
            String listed = avoid.stream()
                    .map(s -> "\"" + s.getTitle() + "\" by " + s.getArtist())
                    .collect(Collectors.joining(", "));
            sb.append("Already selected — do NOT repeat these songs: ").append(listed).append(".\n\n");
        }

        sb.append("Return ONLY a JSON array of exactly ").append(count).append(" songs. ")
          .append("Format: [{\"title\":\"Song Name\",\"artist\":\"Artist Name\"}]. ")
          .append("No explanations, no markdown — just the JSON array.");

        if (!excludedArtists.isEmpty()) {
            sb.append(" REMINDER: any song by ")
              .append(String.join(", ", excludedArtists))
              .append(" is strictly forbidden.");
        }

        return sb.toString();
    }

    private void validatePrompt(String prompt) {
        if (prompt == null || prompt.trim().isEmpty()) throw new IllegalArgumentException("Prompt cannot be null or empty");
        if (prompt.trim().length() < MIN_PROMPT_LENGTH) throw new IllegalArgumentException("Prompt too short");
        if (prompt.trim().length() > MAX_PROMPT_LENGTH) throw new IllegalArgumentException("Prompt too long");
    }

    private List<Song> parseJsonResponse(String json) {
        if (json == null || json.trim().isEmpty()) throw new GroqApiException("Groq API returned empty content");
        try {
            List<Song> songs = objectMapper.readValue(json, new TypeReference<List<Song>>() {});
            if (songs == null || songs.isEmpty()) throw new GroqApiException("Groq API returned empty song list");
            log.info("Parsed {} songs from Groq response", songs.size());
            return songs;
        } catch (Exception e) {
            log.error("Failed to parse Groq response: {}", json, e);
            throw new GroqApiException("Failed to parse AI response", e);
        }
    }
}
