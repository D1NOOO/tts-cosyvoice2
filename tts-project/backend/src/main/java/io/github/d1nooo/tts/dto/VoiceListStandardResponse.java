package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Voice List Standard Response - OpenAI TTS API compatible format
 */
public class VoiceListStandardResponse {

    @JsonProperty("voices")
    private List<VoiceInfo> voices;

    @JsonProperty("total")
    private Integer total;

    // Default constructor
    public VoiceListStandardResponse() {}

    // Constructors
    public VoiceListStandardResponse(List<VoiceInfo> voices) {
        this.voices = voices;
        this.total = voices != null ? voices.size() : 0;
    }

    public VoiceListStandardResponse(List<VoiceInfo> voices, Integer total) {
        this.voices = voices;
        this.total = total;
    }

    // Getters and Setters
    public List<VoiceInfo> getVoices() {
        return voices;
    }

    public void setVoices(List<VoiceInfo> voices) {
        this.voices = voices;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }
}
