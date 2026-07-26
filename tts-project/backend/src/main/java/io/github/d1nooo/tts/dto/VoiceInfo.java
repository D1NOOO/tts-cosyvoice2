package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Voice Information - Standard API format
 */
public class VoiceInfo {

    @JsonProperty("id")
    private String id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("language")
    private String language;

    @JsonProperty("gender")
    private String gender;

    @JsonProperty("category")
    private String category;

    @JsonProperty("locale")
    private String locale;

    @JsonProperty("description")
    private String description;

    // Default constructor
    public VoiceInfo() {}

    // Constructors
    public VoiceInfo(String id, String name, String language, String gender) {
        this.id = id;
        this.name = name;
        this.language = language;
        this.gender = gender;
    }

    public VoiceInfo(String id, String name, String language, String gender, String category, String locale, String description) {
        this.id = id;
        this.name = name;
        this.language = language;
        this.gender = gender;
        this.category = category;
        this.locale = locale;
        this.description = description;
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

    public String getLanguage() {
        return language;
    }

    public void setLanguage(String language) {
        this.language = language;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
