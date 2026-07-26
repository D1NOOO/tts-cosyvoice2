package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Error Detail - Standard API error response format
 */
public class ErrorDetail {

    @JsonProperty("message")
    private String message;

    @JsonProperty("type")
    private String type;

    @JsonProperty("code")
    private String code;

    @JsonProperty("param")
    private String param;

    // Default constructor
    public ErrorDetail() {}

    // Constructors
    public ErrorDetail(String message, String type) {
        this.message = message;
        this.type = type;
    }

    public ErrorDetail(String message, String type, String code) {
        this.message = message;
        this.type = type;
        this.code = code;
    }

    public ErrorDetail(String message, String type, String code, String param) {
        this.message = message;
        this.type = type;
        this.code = code;
        this.param = param;
    }

    // Getters and Setters
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getParam() {
        return param;
    }

    public void setParam(String param) {
        this.param = param;
    }
}
