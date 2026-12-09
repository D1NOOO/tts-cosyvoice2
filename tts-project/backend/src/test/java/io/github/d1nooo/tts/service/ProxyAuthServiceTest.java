package io.github.d1nooo.tts.service;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProxyAuthServiceTest {

    @Test
    void acceptsConfiguredSecretViaBearerHeader() {
        ProxyAuthService service = serviceWithSecret("s3cret");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer s3cret");

        assertTrue(service.isConfigured());
        assertTrue(service.matches(request));
        assertDoesNotThrow(() -> service.validate(request));
    }

    @Test
    void acceptsConfiguredSecretViaApiKeyHeader() {
        ProxyAuthService service = serviceWithSecret("s3cret");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-API-Key", "s3cret");

        assertTrue(service.matches(request));
    }

    @Test
    void rejectsWrongOrMissingTokenWhenConfigured() {
        ProxyAuthService service = serviceWithSecret("s3cret");

        MockHttpServletRequest wrong = new MockHttpServletRequest();
        wrong.addHeader("Authorization", "Bearer nope");
        assertFalse(service.matches(wrong));
        assertThrows(SecurityException.class, () -> service.validate(wrong));

        assertFalse(service.matches(new MockHttpServletRequest()));
    }

    @Test
    void unconfiguredSecretNeverMatchesButKeepsApiAuthDisabled() {
        ProxyAuthService service = serviceWithSecret("  ");
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer anything");

        assertFalse(service.isConfigured());
        // matches() fails closed so the login endpoint refuses to unlock...
        assertFalse(service.matches(request));
        // ...while protected APIs keep the documented "auth disabled" local dev mode.
        assertDoesNotThrow(() -> service.validate(request));
    }

    private ProxyAuthService serviceWithSecret(String secret) {
        ProxyAuthService service = new ProxyAuthService();
        ReflectionTestUtils.setField(service, "webSecret", secret);
        return service;
    }
}
