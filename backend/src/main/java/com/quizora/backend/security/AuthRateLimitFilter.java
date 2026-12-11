package com.quizora.backend.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Simple in-memory rate limiter for authentication endpoints
 * (login / register / register-institutional / join-code).
 * Allows at most {@link #MAX_ATTEMPTS} attempts per client IP per endpoint
 * per minute, then returns the standard JSON error body with HTTP 429.
 * Note: per-instance memory — swap for Redis/DB if the API is scaled out.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthRateLimitFilter extends OncePerRequestFilter {

    private static final int MAX_ATTEMPTS = 20;
    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final Map<String, Deque<Instant>> hitsByKey = new ConcurrentHashMap<>();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String uri = request.getRequestURI();
        boolean isAuthAttempt = uri.startsWith("/api/auth/")
                && "POST".equalsIgnoreCase(request.getMethod())
                && !uri.equals("/api/auth/logout");
        return !isAuthAttempt;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        String key = clientIp(request) + "|" + request.getRequestURI();
        Deque<Instant> hits = hitsByKey.computeIfAbsent(key, ignored -> new ArrayDeque<>());
        Instant now = Instant.now();

        synchronized (hits) {
            while (!hits.isEmpty() && hits.peekFirst().isBefore(now.minus(WINDOW))) {
                hits.pollFirst();
            }
            if (hits.size() >= MAX_ATTEMPTS) {
                writeTooManyRequests(request, response);
                return;
            }
            hits.addLast(now);
        }

        filterChain.doFilter(request, response);
    }

    private String clientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private void writeTooManyRequests(HttpServletRequest request,
                                      HttpServletResponse response) throws IOException {
        response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getOutputStream(), Map.of(
                "status", HttpStatus.TOO_MANY_REQUESTS.value(),
                "error", HttpStatus.TOO_MANY_REQUESTS.getReasonPhrase(),
                "message", "Too many authentication attempts. Please wait a minute and try again.",
                "path", request.getRequestURI(),
                "timestamp", Instant.now().toString()));
    }
}
