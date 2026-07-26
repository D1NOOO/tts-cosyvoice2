package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Error Response - Standard API error response format
 */
public class ErrorResponse {

    @JsonProperty("error")
    private ErrorDetail error;

    // Default constructor
    public ErrorResponse() {}

    // Constructors
    public ErrorResponse(ErrorDetail error) {
        this.error = error;
    }

    public ErrorResponse(String message, String type) {
        this.error = new ErrorDetail(message, type);
    }

    public ErrorResponse(String message, String type, String code) {
        this.error = new ErrorDetail(message, type, code);
    }

    public ErrorResponse(String message, String type, String code, String param) {
        this.error = new ErrorDetail(message, type, code, param);
    }

    // Getters and Setters
    public ErrorDetail getError() {
        return error;
    }

    public void setError(ErrorDetail error) {
        this.error = error;
    }
}
