package io.github.d1nooo.tts.config;

import io.github.d1nooo.tts.service.ProxyAuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class ProxyAuthFilter extends OncePerRequestFilter {

    private final ProxyAuthService proxyAuthService;

    public ProxyAuthFilter(ProxyAuthService proxyAuthService) {
        this.proxyAuthService = proxyAuthService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (shouldProtect(request)) {
            try {
                proxyAuthService.validate(request);
            } catch (SecurityException ex) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":{\"message\":\"Invalid or missing API token\",\"type\":\"authentication_error\",\"code\":\"unauthorized\"}}");
                return;
            }
        }
        filterChain.doFilter(request, response);
    }

    private boolean shouldProtect(HttpServletRequest request) {
        String path = request.getRequestURI();
        if (path == null) {
            return false;
        }

        if (path.equals("/v1/health") || path.equals("/api/tts/health") || path.equals("/api/tts/v1/health")) {
            return false;
        }

        return path.startsWith("/v1/")
                || path.startsWith("/api/tts/speech")
                || path.startsWith("/api/tts/voice/")
                || path.startsWith("/api/tts/v1/");
    }
}
