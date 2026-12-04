package io.github.d1nooo.tts.service;

import io.github.d1nooo.tts.dto.StandardTtsRequest;
import io.github.d1nooo.tts.exception.StreamingUnavailableException;
import io.github.d1nooo.tts.exception.TtsApiException;
import io.github.d1nooo.tts.provider.SpeechProvider;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.concurrent.Semaphore;

@Service
public class Mp3StreamingService {
    private static final int BUFFER_BYTES = 16 * 1024;
    private final SpeechProvider provider;
    private final TtsPresetResolver presets;
    private final AudioResponseHeaders audioHeaders;
    private final boolean enabled;
    private final Semaphore slots;

    public Mp3StreamingService(SpeechProvider provider, TtsPresetResolver presets,
                              AudioResponseHeaders audioHeaders,
                              @Value("${tts.streaming.mp3-enabled:true}") boolean enabled,
                              @Value("${tts.streaming.max-concurrent:8}") int maxConcurrent) {
        if (maxConcurrent < 1) {
            throw new IllegalArgumentException("tts.streaming.max-concurrent must be positive");
        }
        this.provider = provider;
        this.presets = presets;
        this.audioHeaders = audioHeaders;
        this.enabled = enabled;
        this.slots = new Semaphore(maxConcurrent);
    }

    /** Streams one request at a time on the current servlet thread, with a bounded admission limit. */
    public void write(StandardTtsRequest request, HttpServletResponse response) throws IOException {
        if (!"audio".equals(request.getStreamFormat())) {
            throw new IllegalArgumentException("stream_format currently supports audio only");
        }
        if (Boolean.FALSE.equals(request.getStream())) {
            throw new IllegalArgumentException("stream=false conflicts with stream_format=audio");
        }
        // Default buffered sampling rates are left unchanged. This branch uses the
        // upstream's documented MP3 rates, unless a preset supplies one.
        if (request.getSampleRate() == null && (request.getPreset() == null || request.getPreset().isBlank())) {
            request.setSampleRate(44100);
        }
        StandardTtsRequest resolved = presets.resolve(request);
        if (resolved.getResponseFormat() == null) {
            resolved.setResponseFormat("mp3");
        }
        if (!"mp3".equalsIgnoreCase(resolved.getResponseFormat())) {
            throw new IllegalArgumentException("stream_format=audio currently supports MP3 only");
        }
        if (resolved.getSampleRate() != 32000 && resolved.getSampleRate() != 44100) {
            throw new IllegalArgumentException("MP3 streaming sample_rate must be 32000 or 44100");
        }
        if (!enabled) {
            throw new StreamingUnavailableException("MP3 streaming is disabled; omit stream_format to download audio");
        }
        if (!slots.tryAcquire()) {
            throw new StreamingUnavailableException("MP3 streaming is busy; try again later");
        }

        resolved.setResponseFormat("mp3");
        resolved.setStream(true);
        try (SpeechProvider.Audio audio = provider.open(presets.toInternalRequest(resolved))) {
            InputStream input = audio.input();
            byte[] buffer = new byte[BUFFER_BYTES];
            int count = input.read(buffer);
            if (count == -1) {
                throw new TtsApiException("语音供应商没有返回音频", 502, "");
            }
            audioHeaders.build(resolved)
                    .forEach((name, values) -> values.forEach(value -> response.addHeader(name, value)));
            response.setHeader("X-Accel-Buffering", "no");
            OutputStream output = response.getOutputStream();
            do {
                output.write(buffer, 0, count);
                output.flush();
                count = input.read(buffer);
            } while (count != -1);
        } catch (IOException ex) {
            if (response.isCommitted()) {
                throw ex;
            }
            throw new TtsApiException("读取语音供应商响应失败", 502, "", ex);
        } finally {
            slots.release();
        }
    }
}
