package io.github.d1nooo.tts.dto;

public class VoiceDto {
    private String model;
    private String customName;
    private String text;
    private String uri;

    // Constructors
    public VoiceDto() {}

    public VoiceDto(String model, String customName, String text, String uri) {
        this.model = model;
        this.customName = customName;
        this.text = text;
        this.uri = uri;
    }

    // Getters and Setters
    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getCustomName() {
        return customName;
    }

    public void setCustomName(String customName) {
        this.customName = customName;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}