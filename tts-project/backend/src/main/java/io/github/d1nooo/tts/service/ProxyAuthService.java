package io.github.d1nooo.tts.service;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Service
public class ProxyAuthService {

    private static final Logger logger = LoggerFactory.getLogger(ProxyAuthService.class);

    @Value("${tts.web.secret:}")
    private String webSecret;

    @PostConstruct
    void logConfigurationState() {
        if (isConfigured()) {
            logger.info("Web access control is enabled (TTS_WEB_SECRET is set).");
        } else {
            logger.warn("TTS_WEB_SECRET is not set: web/API authentication is DISABLED. "
                    + "The login page will refuse to unlock instead of accepting any password.");
        }
    }

    /**
     * Whether an access secret is configured on the server.
     * When it is not configured, API authentication is disabled by design (local development mode).
     */
    public boolean isConfigured() {
        return webSecret != null && !webSecret.trim().isEmpty();
    }

    public void validate(HttpServletRequest request) {
        if (!isConfigured()) {
            return;
        }

        if (!matches(request)) {
            throw new SecurityException("Invalid or missing API token");
        }
    }

    /**
     * Whether the request carries the configured access secret.
     * Always false when no secret is configured, so callers can fail closed.
     */
    public boolean matches(HttpServletRequest request) {
        if (!isConfigured()) {
            return false;
        }

        String token = extractToken(request);
        return token != null && constantTimeEquals(webSecret, token);
    }

    private boolean constantTimeEquals(String expected, String actual) {
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                actual.getBytes(StandardCharsets.UTF_8));
    }

    private String extractToken(HttpServletRequest request) {
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return authorization.substring(7).trim();
        }

        String apiKey = request.getHeader("X-API-Key");
        return apiKey != null ? apiKey.trim() : null;
    }
}
