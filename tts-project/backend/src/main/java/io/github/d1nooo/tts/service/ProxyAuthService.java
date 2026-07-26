package io.github.d1nooo.tts.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ProxyAuthService {

    @Value("${tts.web.secret:}")
    private String webSecret;

    public void validate(HttpServletRequest request) {
        if (webSecret == null || webSecret.trim().isEmpty()) {
            return;
        }

        String token = extractToken(request);
        if (!webSecret.equals(token)) {
            throw new SecurityException("Invalid or missing API token");
        }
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
