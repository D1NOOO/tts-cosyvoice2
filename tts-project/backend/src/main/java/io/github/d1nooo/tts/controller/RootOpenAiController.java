package io.github.d1nooo.tts.controller;

import io.github.d1nooo.tts.annotation.RateLimit;
import io.github.d1nooo.tts.dto.ModelsResponse;
import io.github.d1nooo.tts.dto.StandardTtsRequest;
import io.github.d1nooo.tts.dto.VoiceListStandardResponse;
import io.github.d1nooo.tts.service.AudioResponseHeaders;
import io.github.d1nooo.tts.service.ProxyAuthService;
import io.github.d1nooo.tts.service.Mp3StreamingService;
import io.github.d1nooo.tts.service.TtsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@CrossOrigin(origins = "*")
public class RootOpenAiController {

    private final TtsService ttsService;
    private final ProxyAuthService proxyAuthService;
    private final AudioResponseHeaders audioResponseHeaders;
    private final Mp3StreamingService mp3StreamingService;

    public RootOpenAiController(TtsService ttsService, ProxyAuthService proxyAuthService,
                                AudioResponseHeaders audioResponseHeaders,
                                Mp3StreamingService mp3StreamingService) {
        this.ttsService = ttsService;
        this.proxyAuthService = proxyAuthService;
        this.audioResponseHeaders = audioResponseHeaders;
        this.mp3StreamingService = mp3StreamingService;
    }

    @GetMapping("/v1/health")
    public ResponseEntity<String> healthCheck() {
        return ResponseEntity.ok("OK");
    }

    @RateLimit
    @PostMapping("/v1/audio/speech")
    public void generateSpeech(@Valid @RequestBody StandardTtsRequest request,
                               HttpServletRequest httpRequest, HttpServletResponse response) throws IOException {
        proxyAuthService.validate(httpRequest);
        if (request.getStreamFormat() != null) {
            mp3StreamingService.write(request, response);
            return;
        }
        StandardTtsRequest resolvedRequest = ttsService.resolveStandardRequest(request);
        byte[] audioData = ttsService.generateSpeechStandard(resolvedRequest);
        audioResponseHeaders.build(resolvedRequest)
                .forEach((name, values) -> values.forEach(value -> response.addHeader(name, value)));
        response.setContentLength(audioData.length);
        response.getOutputStream().write(audioData);
    }

    @RateLimit
    @GetMapping("/v1/audio/speech")
    public ResponseEntity<byte[]> generateSpeechGet(
            @RequestParam(value = "model", required = false) String model,
            @RequestParam("input") String input,
            @RequestParam("voice") String voice,
            @RequestParam(value = "response_format", required = false) String responseFormat,
            @RequestParam(value = "responseFormat", required = false) String responseFormatCamel,
            @RequestParam(value = "sample_rate", required = false) Integer sampleRate,
            @RequestParam(value = "sampleRate", required = false) Integer sampleRateCamel,
            @RequestParam(value = "channels", required = false) Integer channels,
            @RequestParam(value = "bit_depth", required = false) Integer bitDepth,
            @RequestParam(value = "bitDepth", required = false) Integer bitDepthCamel,
            @RequestParam(value = "stream", required = false) Boolean stream,
            @RequestParam(value = "speed", required = false) Double speed,
            @RequestParam(value = "gain", required = false) Double gain,
            @RequestParam(value = "chunk_mode", required = false) String chunkMode,
            @RequestParam(value = "chunkMode", required = false) String chunkModeCamel,
            @RequestParam(value = "client", required = false) String client,
            @RequestParam(value = "cache", required = false) Boolean cache,
            @RequestParam(value = "timeout_ms", required = false) Integer timeoutMs,
            @RequestParam(value = "timeoutMs", required = false) Integer timeoutMsCamel,
            @RequestParam(value = "preset", required = false) String preset,
            HttpServletRequest httpRequest) {
        proxyAuthService.validate(httpRequest);

        StandardTtsRequest request = new StandardTtsRequest(model, input, voice);
        request.setResponseFormat(firstNonNull(responseFormat, responseFormatCamel));
        request.setSampleRate(firstNonNull(sampleRate, sampleRateCamel));
        request.setChannels(channels);
        request.setBitDepth(firstNonNull(bitDepth, bitDepthCamel));
        request.setStream(stream);
        request.setSpeed(speed);
        request.setGain(gain);
        request.setChunkMode(firstNonNull(chunkMode, chunkModeCamel));
        request.setClient(client);
        request.setCache(cache);
        request.setTimeoutMs(firstNonNull(timeoutMs, timeoutMsCamel));
        request.setPreset(preset);

        StandardTtsRequest resolvedRequest = ttsService.resolveStandardRequest(request);
        byte[] audioData = ttsService.generateSpeechStandard(resolvedRequest);
        HttpHeaders headers = audioResponseHeaders.build(resolvedRequest);
        return new ResponseEntity<>(audioData, headers, HttpStatus.OK);
    }

    @GetMapping("/v1/audio/voices")
    public ResponseEntity<VoiceListStandardResponse> getVoices(HttpServletRequest httpRequest) {
        proxyAuthService.validate(httpRequest);
        return ResponseEntity.ok(ttsService.getStandardVoices());
    }

    @GetMapping("/v1/models")
    public ResponseEntity<ModelsResponse> getModels(HttpServletRequest httpRequest) {
        proxyAuthService.validate(httpRequest);
        return ResponseEntity.ok(ttsService.getModels());
    }

    private <T> T firstNonNull(T first, T second) {
        return first != null ? first : second;
    }
}
