package io.github.d1nooo.tts.controller;

import io.github.d1nooo.tts.dto.ErrorResponse;
import io.github.d1nooo.tts.service.ProxyAuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Dedicated endpoint for the web login page.
 *
 * <p>Unlike the protected API endpoints, this endpoint never treats "no secret configured" as
 * success: it returns 503 so the UI can tell the user that access control is disabled instead of
 * silently accepting any password.</p>
 */
@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final ProxyAuthService proxyAuthService;

    public AuthController(ProxyAuthService proxyAuthService) {
        this.proxyAuthService = proxyAuthService;
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verify(HttpServletRequest request) {
        if (!proxyAuthService.isConfigured()) {
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(new ErrorResponse(
                            "TTS_WEB_SECRET is not configured on the server; web access control is disabled.",
                            "configuration_error",
                            "auth_not_configured"));
        }

        if (!proxyAuthService.matches(request)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(
                            "Invalid access password.",
                            "authentication_error",
                            "unauthorized"));
        }

        return ResponseEntity.ok(Map.of("ok", true));
    }
}
