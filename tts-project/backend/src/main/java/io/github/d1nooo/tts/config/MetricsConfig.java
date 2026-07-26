package io.github.d1nooo.tts.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.Metrics;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import io.micrometer.core.instrument.binder.MeterBinder;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prometheus Metrics Configuration for TTS Service
 */
@Component
public class MetricsConfig implements MeterBinder {

    // Counters
    private static final String TTS_REQUESTS_TOTAL = "tts_requests_total";
    private static final String TTS_ERRORS_TOTAL = "tts_errors_total";
    private static final String TTS_VOICE_OPERATIONS_TOTAL = "tts_voice_operations_total";

    // Timers
    private static final String TTS_RESPONSE_DURATION = "tts_response_duration_seconds";

    // Gauges
    private static final String TTS_ACTIVE_REQUESTS = "tts_active_requests";

    // Metrics instances
    private Counter ttsRequestsCounter = Counter.builder(TTS_REQUESTS_TOTAL)
            .description("Total number of TTS requests processed")
            .register(Metrics.globalRegistry);
    private Counter ttsErrorsCounter = Counter.builder(TTS_ERRORS_TOTAL)
            .description("Total number of TTS errors occurred")
            .register(Metrics.globalRegistry);
    private Counter ttsVoiceOperationsCounter = Counter.builder(TTS_VOICE_OPERATIONS_TOTAL)
            .description("Total number of voice operations (upload/delete/list)")
            .register(Metrics.globalRegistry);
    private Timer ttsResponseTimer = Timer.builder(TTS_RESPONSE_DURATION)
            .description("Duration of TTS responses in seconds")
            .register(Metrics.globalRegistry);

    // Atomic counters for thread-safe operations
    private final AtomicInteger activeRequests = new AtomicInteger(0);

    @Override
    public void bindTo(MeterRegistry registry) {
        // Counter for total TTS requests
        ttsRequestsCounter = Counter.builder(TTS_REQUESTS_TOTAL)
                .description("Total number of TTS requests processed")
                .register(registry);

        // Counter for total TTS errors
        ttsErrorsCounter = Counter.builder(TTS_ERRORS_TOTAL)
                .description("Total number of TTS errors occurred")
                .register(registry);

        // Counter for voice operations (upload/delete/list)
        ttsVoiceOperationsCounter = Counter.builder(TTS_VOICE_OPERATIONS_TOTAL)
                .description("Total number of voice operations (upload/delete/list)")
                .register(registry);

        // Timer for response duration
        ttsResponseTimer = Timer.builder(TTS_RESPONSE_DURATION)
                .description("Duration of TTS responses in seconds")
                .register(registry);

        // Gauge for active requests
        Gauge.builder(TTS_ACTIVE_REQUESTS, activeRequests, AtomicInteger::get)
                .description("Number of active TTS requests")
                .register(registry);
    }

    /**
     * Increment active requests count
     */
    public void incrementActiveRequests() {
        activeRequests.incrementAndGet();
    }

    /**
     * Decrement active requests count
     */
    public void decrementActiveRequests() {
        activeRequests.decrementAndGet();
    }

    /**
     * Get current active requests count
     */
    public int getActiveRequests() {
        return activeRequests.get();
    }

    /**
     * Get TTS requests counter
     */
    public Counter getTtsRequestsCounter() {
        return ttsRequestsCounter;
    }

    /**
     * Get TTS errors counter
     */
    public Counter getTtsErrorsCounter() {
        return ttsErrorsCounter;
    }

    /**
     * Get TTS voice operations counter
     */
    public Counter getTtsVoiceOperationsCounter() {
        return ttsVoiceOperationsCounter;
    }

    /**
     * Get TTS response timer
     */
    public Timer getTtsResponseTimer() {
        return ttsResponseTimer;
    }
}
