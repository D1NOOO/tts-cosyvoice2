package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

/**
 * Model Information - Standard API format
 */
public class ModelInfo {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("type")
    private String type;

    @JsonProperty("capabilities")
    private Map<String, Object> capabilities;

    // Default constructor
    public ModelInfo() {}

    // Constructors
    public ModelInfo(String id, String name, String type) {
        this.id = id;
        this.name = name;
        this.type = type;
    }

    public ModelInfo(String id, String name, String type, Map<String, Object> capabilities) {
        this.id = id;
        this.name = name;
        this.type = type;
        this.capabilities = capabilities;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Map<String, Object> getCapabilities() {
        return capabilities;
    }

    public void setCapabilities(Map<String, Object> capabilities) {
        this.capabilities = capabilities;
    }
}
