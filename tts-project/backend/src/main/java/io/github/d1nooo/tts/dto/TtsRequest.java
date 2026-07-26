package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TtsRequest {
    private String model = "FunAudioLLM/CosyVoice2-0.5B";
    private String input;
    private String voice;
    @JsonProperty("response_format")
    @JsonAlias("responseFormat")
    private String responseFormat = "mp3";
    @JsonProperty("sample_rate")
    @JsonAlias("sampleRate")
    private Integer sampleRate = 32000;
    private Boolean stream = true;
    private Double speed = 1.0;
    private Double gain = 0.0;
    private Integer channels = 1;
    @JsonProperty("bit_depth")
    @JsonAlias("bitDepth")
    private Integer bitDepth = 16;
    @JsonProperty("chunk_mode")
    @JsonAlias("chunkMode")
    private String chunkMode;
    private String client;
    private Boolean cache;
    @JsonProperty("timeout_ms")
    @JsonAlias("timeoutMs")
    private Integer timeoutMs;
    private String preset;

    // Constructors
    public TtsRequest() {}

    public TtsRequest(String input) {
        this.input = input;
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

    public Double getSpeed() {
        return speed;
    }

    public void setSpeed(Double speed) {
        this.speed = speed;
    }

    public Double getGain() {
        return gain;
    }

    public void setGain(Double gain) {
        this.gain = gain;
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
