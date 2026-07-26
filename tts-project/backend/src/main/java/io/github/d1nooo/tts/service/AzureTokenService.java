package io.github.d1nooo.tts.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Issues and validates short-lived access tokens for the Azure-compatible
 * {@code /sts/v1.0/issueToken} endpoint.
 *
 * <p>Tokens are stateless: {@code base64url(expiryMillis) + "." + base64url(hmacSha256(expiryMillis))},
 * signed with the gateway secret ({@code tts.web.secret}). When no secret is configured a random
 * per-instance key is used so the token flow still works while authentication is disabled.
 */
@Service
public class AzureTokenService {

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private final byte[] signingKey;
    private final long tokenTtlMillis;

    public AzureTokenService(@Value("${tts.web.secret:}") String webSecret,
                             @Value("${tts.azure.token-ttl-minutes:10}") long tokenTtlMinutes) {
        if (webSecret == null || webSecret.trim().isEmpty()) {
            byte[] randomKey = new byte[32];
            new SecureRandom().nextBytes(randomKey);
            this.signingKey = randomKey;
        } else {
            this.signingKey = webSecret.getBytes(StandardCharsets.UTF_8);
        }
        this.tokenTtlMillis = tokenTtlMinutes * 60_000L;
    }

    /**
     * Issues a token that expires after the configured TTL.
     */
    public String issueToken() {
        String payload = Long.toString(System.currentTimeMillis() + tokenTtlMillis);
        Base64.Encoder encoder = Base64.getUrlEncoder().withoutPadding();
        return encoder.encodeToString(payload.getBytes(StandardCharsets.UTF_8))
                + "." + encoder.encodeToString(sign(payload));
    }

    /**
     * Returns {@code true} if the token has a valid signature and has not expired.
     */
    public boolean isValid(String token) {
        if (token == null || token.isEmpty()) {
            return false;
        }
        int separator = token.indexOf('.');
        if (separator <= 0 || separator == token.length() - 1) {
            return false;
        }
        try {
            Base64.Decoder decoder = Base64.getUrlDecoder();
            String payload = new String(decoder.decode(token.substring(0, separator)), StandardCharsets.UTF_8);
            byte[] providedSignature = decoder.decode(token.substring(separator + 1));
            if (!MessageDigest.isEqual(sign(payload), providedSignature)) {
                return false;
            }
            return Long.parseLong(payload) > System.currentTimeMillis();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private byte[] sign(String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(signingKey, HMAC_ALGORITHM));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Unable to sign token", e);
        }
    }
}
