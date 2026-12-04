package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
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
    @JsonAlias("responseFormat")
    private String responseFormat;

    @JsonProperty("speed")
    @DecimalMin(value = "0.25", message = "speed must be at least 0.25")
    @DecimalMax(value = "4.0", message = "speed must be at most 4.0")
    private Double speed = 1.0;

    @JsonProperty("sample_rate")
    @JsonAlias("sampleRate")
    @Min(value = 8000, message = "sample_rate must be at least 8000")
    @Max(value = 48000, message = "sample_rate must be at most 48000")
    private Integer sampleRate;

    @JsonProperty("stream")
    private Boolean stream;

    @JsonProperty("stream_format")
    private String streamFormat;

    @JsonProperty("channels")
    @Min(value = 1, message = "channels must be at least 1")
    @Max(value = 2, message = "channels must be at most 2")
    private Integer channels;

    @JsonProperty("bit_depth")
    @JsonAlias("bitDepth")
    private Integer bitDepth;

    @JsonProperty("gain")
    private Double gain;

    @JsonProperty("chunk_mode")
    @JsonAlias("chunkMode")
    private String chunkMode;

    @JsonProperty("client")
    private String client;

    @JsonProperty("cache")
    private Boolean cache;

    @JsonProperty("timeout_ms")
    @JsonAlias("timeoutMs")
    private Integer timeoutMs;

    @JsonProperty("preset")
    private String preset;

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

    public String getStreamFormat() {
        return streamFormat;
    }

    public void setStreamFormat(String streamFormat) {
        this.streamFormat = streamFormat;
    }

    public Boolean getStream() {
        return stream;
    }

    public void setStream(Boolean stream) {
        this.stream = stream;
    }

    public Integer getChannels() {
        return channels;
    }

    public void setChannels(Integer channels) {
        this.channels = channels;
    }

    public Integer getBitDepth() {
        return bitDepth;
    }

    public void setBitDepth(Integer bitDepth) {
        this.bitDepth = bitDepth;
    }

    public Double getGain() {
        return gain;
    }

    public void setGain(Double gain) {
        this.gain = gain;
    }

    public String getChunkMode() {
        return chunkMode;
    }

    public void setChunkMode(String chunkMode) {
        this.chunkMode = chunkMode;
    }

    public String getClient() {
        return client;
    }

    public void setClient(String client) {
        this.client = client;
    }

    public Boolean getCache() {
        return cache;
    }

    public void setCache(Boolean cache) {
        this.cache = cache;
    }

    public Integer getTimeoutMs() {
        return timeoutMs;
    }

    public void setTimeoutMs(Integer timeoutMs) {
        this.timeoutMs = timeoutMs;
    }

    public String getPreset() {
        return preset;
    }

    public void setPreset(String preset) {
        this.preset = preset;
    }
}
