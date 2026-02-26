package com.example.tts.dto;

public class DeleteVoiceRequest {
    private String uri;

    // Constructors
    public DeleteVoiceRequest() {}

    public DeleteVoiceRequest(String uri) {
        this.uri = uri;
    }

    // Getters and Setters
    public String getUri() {
        return uri;
    }

    public void setUri(String uri) {
        this.uri = uri;
    }
}