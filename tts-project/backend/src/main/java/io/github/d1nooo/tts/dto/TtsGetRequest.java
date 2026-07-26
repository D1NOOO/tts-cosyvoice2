package io.github.d1nooo.tts.dto;

public class TtsGetRequest {
    private String model = "FunAudioLLM/CosyVoice2-0.5B";
    private String input;
    private String voice;
    private String responseFormat = "mp3";
    private Integer sampleRate = 44100;
    private Boolean stream = true;
    private Double speed = 1.0;
    private Double gain = 0.0;

    public TtsGetRequest() {}

    public TtsGetRequest(String input, String voice) {
        this.input = input;
        this.voice = voice;
    }

    public TtsGetRequest(String model, String input, String voice) {
        this.model = model;
        this.input = input;
        this.voice = voice;
    }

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
}
