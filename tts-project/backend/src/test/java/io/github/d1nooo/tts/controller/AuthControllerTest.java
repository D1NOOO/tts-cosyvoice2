package io.github.d1nooo.tts.controller;

import io.github.d1nooo.tts.service.ProxyAuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AuthControllerTest {

    private MockMvc configured;
    private MockMvc unconfigured;

    @BeforeEach
    void setUp() {
        configured = mockMvcWithSecret("s3cret");
        unconfigured = mockMvcWithSecret("");
    }

    @Test
    void acceptsCorrectPassword() throws Exception {
        configured.perform(post("/api/auth/verify").header("Authorization", "Bearer s3cret"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ok").value(true));
    }

    @Test
    void rejectsWrongPassword() throws Exception {
        configured.perform(post("/api/auth/verify").header("Authorization", "Bearer nope"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("unauthorized"));
    }

    @Test
    void refusesToUnlockWhenNoSecretIsConfigured() throws Exception {
        unconfigured.perform(post("/api/auth/verify").header("Authorization", "Bearer anything"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.error.code").value("auth_not_configured"));
    }

    private MockMvc mockMvcWithSecret(String secret) {
        ProxyAuthService service = new ProxyAuthService();
        ReflectionTestUtils.setField(service, "webSecret", secret);
        return MockMvcBuilders.standaloneSetup(new AuthController(service)).build();
    }
}
