package io.github.d1nooo.tts.provider;

import io.github.d1nooo.tts.dto.StandardTtsRequest;
import io.github.d1nooo.tts.exception.StreamingUnavailableException;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class SpeechProviderRouter {
    public static final String AZURE_MODEL = "azure-speech";
    public static final List<Integer> AZURE_MP3_RATES = List.of(16000, 24000, 48000);
    private static final List<Integer> SILICONFLOW_MP3_RATES = List.of(32000, 44100);

    private final SiliconFlowSpeechProvider siliconFlow;
    private final AzureUpstreamSpeechProvider azure;

    public SpeechProviderRouter(SiliconFlowSpeechProvider siliconFlow, AzureUpstreamSpeechProvider azure) {
        this.siliconFlow = siliconFlow;
        this.azure = azure;
    }

    public boolean azureEnabled() {
        return azure.enabled();
    }

    private boolean isAzure(StandardTtsRequest request) {
        return AZURE_MODEL.equals(request.getModel());
    }

    public SpeechProvider select(StandardTtsRequest request) {
        if (!isAzure(request)) {
            return siliconFlow; // Preserve forwarding of existing models, including custom IDs.
        }
        if (!azureEnabled()) {
            throw new StreamingUnavailableException("Azure Speech upstream is disabled");
        }
        return azure;
    }

    public void applyStreamingDefaults(StandardTtsRequest request) {
        if (request.getSampleRate() == null && (request.getPreset() == null || request.getPreset().isBlank())) {
            request.setSampleRate(isAzure(request) ? 24000 : 44100);
        }
    }

    public void validateStreamingRate(StandardTtsRequest request) {
        List<Integer> rates = isAzure(request) ? AZURE_MP3_RATES : SILICONFLOW_MP3_RATES;
        if (!rates.contains(request.getSampleRate())) {
            throw new IllegalArgumentException("MP3 streaming sample_rate must be one of " + rates);
        }
    }
}
