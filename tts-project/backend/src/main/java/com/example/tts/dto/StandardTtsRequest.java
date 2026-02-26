package com.example.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/**
 * Standard TTS Request - OpenAI TTS API compatible format
 */
public class StandardTtsRequest {

    @JsonProperty("model")
    @NotNull(message = "model cannot be null")
    @NotBlank(message = "model cannot be blank")
    private String model = "FunAudioLLM/CosyVoice2-0.5B";

    @JsonProperty("input")
    @NotNull(message = "input cannot be null")
    @NotBlank(message = "input cannot be blank")
    private String input;

    @JsonProperty("voice")
    @NotNull(message = "voice cannot be null")
    @NotBlank(message = "voice cannot be blank")
    private String voice;

    @JsonProperty("response_format")
    @NotBlank(message = "response_format cannot be blank")
    private String responseFormat = "mp3";

    @JsonProperty("speed")
    @DecimalMin(value = "0.25", message = "speed must be at least 0.25")
    @DecimalMax(value = "4.0", message = "speed must be at most 4.0")
    private Double speed = 1.0;

    @JsonProperty("sample_rate")
    @Min(value = 8000, message = "sample_rate must be at least 8000")
    @Max(value = 48000, message = "sample_rate must be at most 48000")
    private Integer sampleRate = 24000;

    @JsonProperty("stream")
    private Boolean stream = true;

    // Default constructor
    public StandardTtsRequest() {}

    // Constructors
    public StandardTtsRequest(String input, String voice) {
        this.input = input;
        this.voice = voice;
    }

    public StandardTtsRequest(String model, String input, String voice) {
        this.model = model;
        this.input = input;
        this.voice = voice;
    }

    // Getters and Setters
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getInput() {
        return input;
    }

    public void setInput(String input) {
        this.input = input;
    }

    public String getVoice() {
        return voice;
    }

    public void setVoice(String voice) {
        this.voice = voice;
    }

    public String getResponseFormat() {
        return responseFormat;
    }

    public void setResponseFormat(String responseFormat) {
        this.responseFormat = responseFormat;
    }

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public Integer getSampleRate() {
        return sampleRate;
    }

    public void setSampleRate(Integer sampleRate) {
        this.sampleRate = sampleRate;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }
}
