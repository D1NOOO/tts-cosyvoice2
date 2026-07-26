package io.github.d1nooo.tts.service;

import io.github.d1nooo.tts.dto.StandardTtsRequest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.UUID;

@Component
public class AudioResponseHeaders {

    public HttpHeaders build(StandardTtsRequest request) {
        String responseFormat = normalizeFormat(request.getResponseFormat());
        String requestId = "req_" + UUID.randomUUID().toString().replace("-", "");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(getMediaTypeForFormat(responseFormat));
        headers.setContentDispositionFormData("attachment", "speech." + responseFormat);
        headers.add("X-Audio-Format", getAudioFormat(responseFormat, request.getBitDepth()));
        headers.add("X-Audio-Sample-Rate", String.valueOf(request.getSampleRate()));
        headers.add("X-Audio-Channels", String.valueOf(request.getChannels()));
        headers.add("X-Audio-Bit-Depth", String.valueOf(request.getBitDepth()));
        headers.add("X-TTS-Model", request.getModel());
        headers.add("X-TTS-Voice", request.getVoice());
        headers.add("X-TTS-Request-Id", requestId);
        if (request.getPreset() != null && !request.getPreset().trim().isEmpty()) {
            headers.add("X-TTS-Preset", request.getPreset());
        }
        return headers;
    }

    public MediaType getMediaTypeForFormat(String format) {
        switch (normalizeFormat(format)) {
            case "mp3":
                return MediaType.valueOf("audio/mpeg");
            case "wav":
                return MediaType.valueOf("audio/wav");
            case "opus":
                return MediaType.valueOf("audio/opus");
            case "pcm":
                return MediaType.valueOf("audio/pcm");
            default:
                return MediaType.valueOf("application/octet-stream");
        }
    }

    private String getAudioFormat(String responseFormat, Integer bitDepth) {
        if ("pcm".equals(responseFormat)) {
            int depth = bitDepth != null ? bitDepth : 16;
            return "pcm_s" + depth + "le";
        }
        return responseFormat;
    }

    private String normalizeFormat(String format) {
        if (format == null || format.trim().isEmpty()) {
            return "mp3";
        }
        return format.toLowerCase(Locale.ROOT);
    }
}
