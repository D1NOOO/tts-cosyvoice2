package io.github.d1nooo.tts.controller;

import io.github.d1nooo.tts.dto.AzureVoiceInfo;
import io.github.d1nooo.tts.service.AzureAuthService;
import io.github.d1nooo.tts.service.AzureSpeechService;
import io.github.d1nooo.tts.service.AzureTokenService;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/**
 * Azure Speech service compatible REST endpoints.
 *
 * <p>Implements the subset of the Azure Speech REST API used for text-to-speech, so that
 * clients written against Azure (SDKs, curl scripts, integrations) can point at this
 * gateway instead:
 *
 * <ul>
 *   <li>{@code POST /cognitiveservices/v1} — synthesize speech from SSML</li>
 *   <li>{@code GET /cognitiveservices/voices/list} — list available voices</li>
 *   <li>{@code POST /sts/v1.0/issueToken} — issue a short-lived bearer token</li>
 * </ul>
 *
 * <p>Authentication follows the Azure contract: send the gateway secret as
 * {@code Ocp-Apim-Subscription-Key}, or exchange it for a bearer token via
 * {@code issueToken} and send {@code Authorization: Bearer <token>}.
 */
@RestController
@CrossOrigin(origins = "*")
public class AzureSpeechController {

    private static final Logger logger = LoggerFactory.getLogger(AzureSpeechController.class);

    private final AzureSpeechService azureSpeechService;
    private final AzureAuthService azureAuthService;
    private final AzureTokenService azureTokenService;

    public AzureSpeechController(AzureSpeechService azureSpeechService,
                                 AzureAuthService azureAuthService,
                                 AzureTokenService azureTokenService) {
        this.azureSpeechService = azureSpeechService;
        this.azureAuthService = azureAuthService;
        this.azureTokenService = azureTokenService;
    }

    /**
     * Synthesizes speech from an SSML request body (Azure Speech "text to speech" endpoint).
     */
    @PostMapping(value = "/cognitiveservices/v1", consumes = {"application/ssml+xml", MediaType.TEXT_XML_VALUE,
            MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_PLAIN_VALUE})
    public ResponseEntity<byte[]> synthesize(
            @RequestBody String ssml,
            @RequestHeader(value = "X-Microsoft-OutputFormat", required = false) String outputFormat,
            HttpServletRequest request) {
        azureAuthService.validate(request);

        AzureSpeechService.AudioFormat format = azureSpeechService.resolveOutputFormat(outputFormat);
        AzureSpeechService.SynthesisInput input = azureSpeechService.parseSsml(ssml);

        logger.info("Azure synthesis request - voice: {}, output format: {}, text length: {}",
                input.voiceName(), format.responseFormat() + "/" + format.sampleRate(), input.text().length());

        byte[] audio = azureSpeechService.synthesize(input, format);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.parseMediaType(format.contentType()));
        headers.add("X-RequestId", UUID.randomUUID().toString().replace("-", ""));
        return new ResponseEntity<>(audio, headers, HttpStatus.OK);
    }

    /**
     * Lists available voices in the Azure Speech "voices/list" response format.
     */
    @GetMapping("/cognitiveservices/voices/list")
    public ResponseEntity<List<AzureVoiceInfo>> listVoices(HttpServletRequest request) {
        azureAuthService.validate(request);
        return ResponseEntity.ok(azureSpeechService.listVoices());
    }

    /**
     * Issues a short-lived bearer token in exchange for a valid subscription key
     * (Azure {@code /sts/v1.0/issueToken} endpoint).
     */
    @PostMapping(value = "/sts/v1.0/issueToken", produces = MediaType.TEXT_PLAIN_VALUE)
    public ResponseEntity<String> issueToken(HttpServletRequest request) {
        azureAuthService.validateSubscriptionKey(request);
        return ResponseEntity.ok(azureTokenService.issueToken());
    }
}
