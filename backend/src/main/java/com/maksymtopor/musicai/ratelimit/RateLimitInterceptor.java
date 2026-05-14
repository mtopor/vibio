package com.maksymtopor.musicai.ratelimit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.maksymtopor.musicai.exception.ErrorResponse;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@RequiredArgsConstructor
@Slf4j
public class RateLimitInterceptor implements HandlerInterceptor {

    // Per-IP: 10 requests/min — prevents individual abuse
    private static final int PER_IP_CAPACITY = 10;
    // Global: 100 requests/min — caps Groq API cost regardless of how many users hit it
    private static final int GLOBAL_CAPACITY = 100;
    private static final Duration REFILL_PERIOD = Duration.ofMinutes(1);

    private static final String HEADER_REMAINING = "X-RateLimit-Remaining";
    private static final String HEADER_RETRY_AFTER = "Retry-After";

    private final ObjectMapper objectMapper;

    private final Bucket globalBucket = newBucket(GLOBAL_CAPACITY);

    // ConcurrentHashMap is fine for a single-instance deploy; swap for Redis-backed
    // bucket if the app ever scales horizontally
    private final ConcurrentHashMap<String, Bucket> ipBuckets = new ConcurrentHashMap<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String ip = resolveClientIp(request);
        Bucket ipBucket = ipBuckets.computeIfAbsent(ip, k -> newBucket(PER_IP_CAPACITY));

        ConsumptionProbe ipProbe = ipBucket.tryConsumeAndReturnRemaining(1);
        if (!ipProbe.isConsumed()) {
            log.warn("Per-IP rate limit exceeded for {}", ip);
            rejectRequest(response, ipProbe.getNanosToWaitForRefill());
            return false;
        }

        ConsumptionProbe globalProbe = globalBucket.tryConsumeAndReturnRemaining(1);
        if (!globalProbe.isConsumed()) {
            log.warn("Global rate limit exceeded (triggered by {})", ip);
            rejectRequest(response, globalProbe.getNanosToWaitForRefill());
            return false;
        }

        response.setHeader(HEADER_REMAINING, String.valueOf(ipProbe.getRemainingTokens()));
        return true;
    }

    private Bucket newBucket(int capacity) {
        return Bucket.builder()
                .addLimit(Bandwidth.builder()
                        .capacity(capacity)
                        .refillGreedy(capacity, REFILL_PERIOD)
                        .build())
                .build();
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            return forwarded.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void rejectRequest(HttpServletResponse response, long nanosToWait) throws Exception {
        long retryAfter = TimeUnit.NANOSECONDS.toSeconds(nanosToWait) + 1;
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HEADER_RETRY_AFTER, String.valueOf(retryAfter));

        ErrorResponse body = new ErrorResponse(
                LocalDateTime.now(),
                HttpStatus.TOO_MANY_REQUESTS.value(),
                "Too many requests",
                Map.of("retryAfter", retryAfter + "s")
        );
        objectMapper.writeValue(response.getWriter(), body);
    }
}
