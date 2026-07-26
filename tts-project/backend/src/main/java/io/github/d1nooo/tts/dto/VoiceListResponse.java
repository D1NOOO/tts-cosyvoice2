package io.github.d1nooo.tts.dto;

import java.util.List;

public class VoiceListResponse {
    private List<VoiceDto> result;

    // Constructors
    public VoiceListResponse() {}

    public VoiceListResponse(List<VoiceDto> result) {
        this.result = result;
    }

    // Getters and Setters
    public List<VoiceDto> getResult() {
        return result;
    }

    public void setResult(List<VoiceDto> result) {
        this.result = result;
    }
}