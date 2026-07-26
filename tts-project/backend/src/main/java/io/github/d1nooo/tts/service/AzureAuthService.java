package io.github.d1nooo.tts.service;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

/**
 * Authenticates requests to the Azure-compatible endpoints.
 *
 * <p>Mirrors the Azure Speech service contract: clients send either an
 * {@code Ocp-Apim-Subscription-Key} header containing the gateway secret, or an
 * {@code Authorization: Bearer} token previously obtained from {@code /sts/v1.0/issueToken}.
 * When no gateway secret is configured, authentication is disabled (same behaviour as
 * {@link ProxyAuthService}).
 */
@Service
public class AzureAuthService {

    public static final String SUBSCRIPTION_KEY_HEADER = "Ocp-Apim-Subscription-Key";

    private final String webSecret;
    private final AzureTokenService tokenService;

    public AzureAuthService(@Value("${tts.web.secret:}") String webSecret, AzureTokenService tokenService) {
        this.webSecret = webSecret == null ? "" : webSecret.trim();
        this.tokenService = tokenService;
    }

    /**
     * Validates a synthesis or voices-list request: accepts the subscription key or a bearer token.
     *
     * @throws SecurityException if authentication is enabled and neither credential is valid
     */
    public void validate(HttpServletRequest request) {
        if (webSecret.isEmpty()) {
            return;
        }
        if (matchesSubscriptionKey(request.getHeader(SUBSCRIPTION_KEY_HEADER))) {
            return;
        }
        String authorization = request.getHeader("Authorization");
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)
                && tokenService.isValid(authorization.substring(7).trim())) {
            return;
        }
        throw new SecurityException("Invalid or missing subscription key");
    }

    /**
     * Validates a token-issuance request: only the subscription key is accepted,
     * matching the Azure {@code issueToken} contract.
     *
     * @throws SecurityException if authentication is enabled and the key is invalid
     */
    public void validateSubscriptionKey(HttpServletRequest request) {
        if (webSecret.isEmpty()) {
            return;
        }
        if (!matchesSubscriptionKey(request.getHeader(SUBSCRIPTION_KEY_HEADER))) {
            throw new SecurityException("Invalid or missing subscription key");
        }
    }

    private boolean matchesSubscriptionKey(String candidate) {
        if (candidate == null) {
            return false;
        }
        return MessageDigest.isEqual(
                webSecret.getBytes(StandardCharsets.UTF_8),
                candidate.trim().getBytes(StandardCharsets.UTF_8));
    }
}
