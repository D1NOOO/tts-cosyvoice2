package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;

/**
 * Models Response - OpenAI TTS API compatible format
 */
public class ModelsResponse {

    @JsonProperty("models")
    private List<ModelInfo> models;

    @JsonProperty("total")
    private Integer total;

    // Default constructor
    public ModelsResponse() {}

    // Constructors
    public ModelsResponse(List<ModelInfo> models) {
        this.models = models;
        this.total = models != null ? models.size() : 0;
    }

    public ModelsResponse(List<ModelInfo> models, Integer total) {
        this.models = models;
        this.total = total;
    }

    // Getters and Setters
    public List<ModelInfo> getModels() {
        return models;
    }

    public void setModels(List<ModelInfo> models) {
        this.models = models;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }
}
