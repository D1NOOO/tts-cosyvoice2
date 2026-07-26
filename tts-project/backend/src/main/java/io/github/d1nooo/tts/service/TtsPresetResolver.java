package io.github.d1nooo.tts.service;

import io.github.d1nooo.tts.dto.StandardTtsRequest;
import io.github.d1nooo.tts.dto.TtsRequest;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

@Component
public class TtsPresetResolver {

    private static final String DEFAULT_MODEL = "FunAudioLLM/CosyVoice2-0.5B";

    private final Map<String, AudioPreset> presets = new HashMap<>();

    public TtsPresetResolver() {
        presets.put("web-mp3", new AudioPreset("mp3", 44100, 1, 16, false));
        presets.put("browser-opus", new AudioPreset("opus", 48000, 1, 16, true));
        presets.put("xiaozhi-esp32", new AudioPreset("pcm", 16000, 1, 16, true));
        presets.put("telephony", new AudioPreset("pcm", 8000, 1, 16, true));
        presets.put("high-quality-wav", new AudioPreset("wav", 44100, 1, 16, false));
    }

    public StandardTtsRequest resolve(StandardTtsRequest request) {
        AudioPreset preset = findPreset(request.getPreset());

        if (isBlank(request.getModel())) {
            request.setModel(DEFAULT_MODEL);
        }
        if (isBlank(request.getResponseFormat())) {
            request.setResponseFormat(preset != null ? preset.responseFormat() : "mp3");
        }
        if (request.getSampleRate() == null) {
            request.setSampleRate(preset != null ? preset.sampleRate() : 24000);
        }
        if (request.getChannels() == null) {
            request.setChannels(preset != null ? preset.channels() : 1);
        }
        if (request.getBitDepth() == null) {
            request.setBitDepth(preset != null ? preset.bitDepth() : 16);
        }
        if (request.getStream() == null) {
            request.setStream(preset != null ? preset.stream() : true);
        }
        if (request.getSpeed() == null) {
            request.setSpeed(1.0);
        }
        if (request.getGain() == null) {
            request.setGain(0.0);
        }

        return request;
    }

    public TtsRequest toInternalRequest(StandardTtsRequest request) {
        StandardTtsRequest resolved = resolve(request);

        TtsRequest internalRequest = new TtsRequest();
        internalRequest.setModel(resolved.getModel());
        internalRequest.setInput(resolved.getInput());
        internalRequest.setVoice(resolved.getVoice());
        internalRequest.setResponseFormat(resolved.getResponseFormat());
        internalRequest.setSampleRate(resolved.getSampleRate());
        internalRequest.setStream(resolved.getStream());
        internalRequest.setSpeed(resolved.getSpeed());
        internalRequest.setGain(resolved.getGain());
        internalRequest.setChannels(resolved.getChannels());
        internalRequest.setBitDepth(resolved.getBitDepth());
        internalRequest.setChunkMode(resolved.getChunkMode());
        internalRequest.setClient(resolved.getClient());
        internalRequest.setCache(resolved.getCache());
        internalRequest.setTimeoutMs(resolved.getTimeoutMs());
        internalRequest.setPreset(resolved.getPreset());
        return internalRequest;
    }

    private AudioPreset findPreset(String presetName) {
        if (isBlank(presetName)) {
            return null;
        }

        AudioPreset preset = presets.get(presetName.toLowerCase(Locale.ROOT));
        if (preset == null) {
            throw new IllegalArgumentException("Unknown preset: " + presetName);
        }
        return preset;
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private record AudioPreset(String responseFormat, Integer sampleRate, Integer channels, Integer bitDepth,
                               Boolean stream) {
    }
}
