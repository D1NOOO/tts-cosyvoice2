package io.github.d1nooo.tts.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AzureTokenServiceTest {

    @Test
    void issuedTokenValidates() {
        AzureTokenService service = new AzureTokenService("test-secret", 10);

        String token = service.issueToken();

        assertTrue(service.isValid(token));
    }

    @Test
    void tamperedTokenIsRejected() {
        AzureTokenService service = new AzureTokenService("test-secret", 10);

        String token = service.issueToken();
        String tampered = token.substring(0, token.length() - 2) + "zz";

        assertFalse(service.isValid(tampered));
    }

    @Test
    void tokenSignedWithDifferentSecretIsRejected() {
        AzureTokenService issuer = new AzureTokenService("secret-a", 10);
        AzureTokenService validator = new AzureTokenService("secret-b", 10);

        assertFalse(validator.isValid(issuer.issueToken()));
    }

    @Test
    void expiredTokenIsRejected() {
        AzureTokenService service = new AzureTokenService("test-secret", -1);

        assertFalse(service.isValid(service.issueToken()));
    }

    @Test
    void malformedTokensAreRejected() {
        AzureTokenService service = new AzureTokenService("test-secret", 10);

        assertFalse(service.isValid(null));
        assertFalse(service.isValid(""));
        assertFalse(service.isValid("no-separator"));
        assertFalse(service.isValid(".only-signature"));
        assertFalse(service.isValid("not!base64url."));
        assertFalse(service.isValid("aGVsbG8=.%%%"));
    }

    @Test
    void worksWithoutConfiguredSecret() {
        AzureTokenService service = new AzureTokenService("", 10);

        assertTrue(service.isValid(service.issueToken()));
    }
}
