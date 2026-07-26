package io.github.d1nooo.tts;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.emptyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Boots the full application context and exercises the HTTP layer
 * (filters, controllers, error handling) through MockMvc.
 *
 * <p>A dummy upstream token satisfies the startup validator (which calls
 * System.exit when tts.api.auth-token is blank), so the suite runs without
 * any real credentials. Tests only cover paths that do not require a live
 * SiliconFlow call (the voices list falls back to the built-in voices when
 * the upstream is unreachable).
 */
@SpringBootTest(properties = "tts.api.auth-token=test-dummy-token")
@AutoConfigureMockMvc
class TtsApplicationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void healthEndpointResponds() throws Exception {
        mockMvc.perform(get("/api/tts/health"))
                .andExpect(status().isOk())
                .andExpect(content().string("OK"));
    }

    @Test
    void issueTokenReturnsToken() throws Exception {
        mockMvc.perform(post("/sts/v1.0/issueToken"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(emptyString())));
    }

    @Test
    void azureVoicesListReturnsBuiltinVoices() throws Exception {
        mockMvc.perform(get("/cognitiveservices/voices/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].ShortName").value("alex"))
                .andExpect(jsonPath("$[0].Gender").value("Male"));
    }

    @Test
    void azureSynthesisRejectsInvalidSsml() throws Exception {
        mockMvc.perform(post("/cognitiveservices/v1")
                        .contentType("application/ssml+xml")
                        .content("this is not xml"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void azureSynthesisRejectsUnknownOutputFormat() throws Exception {
        mockMvc.perform(post("/cognitiveservices/v1")
                        .contentType("application/ssml+xml")
                        .header("X-Microsoft-OutputFormat", "bogus-format")
                        .content("<speak version='1.0'><voice name='alex'>hi</voice></speak>"))
                .andExpect(status().isBadRequest());
    }
}
