package io.github.d1nooo.tts.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Voice entry in the Azure Speech "voices/list" response format.
 * Field names follow the PascalCase convention used by the Azure Speech REST API.
 */
public class AzureVoiceInfo {

    @JsonProperty("Name")
    private String name;

    @JsonProperty("DisplayName")
    private String displayName;

    @JsonProperty("LocalName")
    private String localName;

    @JsonProperty("ShortName")
    private String shortName;

    @JsonProperty("Gender")
    private String gender;

    @JsonProperty("Locale")
    private String locale;

    @JsonProperty("LocaleName")
    private String localeName;

    @JsonProperty("SampleRateHertz")
    private String sampleRateHertz;

    @JsonProperty("VoiceType")
    private String voiceType;

    @JsonProperty("Status")
    private String status;

    public AzureVoiceInfo() {
    }

    public AzureVoiceInfo(String name, String displayName, String localName, String shortName,
                          String gender, String locale, String localeName, String sampleRateHertz,
                          String voiceType, String status) {
        this.name = name;
        this.displayName = displayName;
        this.localName = localName;
        this.shortName = shortName;
        this.gender = gender;
        this.locale = locale;
        this.localeName = localeName;
        this.sampleRateHertz = sampleRateHertz;
        this.voiceType = voiceType;
        this.status = status;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDisplayName() {
        return displayName;
    }

    public void setDisplayName(String displayName) {
        this.displayName = displayName;
    }

    public String getLocalName() {
        return localName;
    }

    public void setLocalName(String localName) {
        this.localName = localName;
    }

    public String getShortName() {
        return shortName;
    }

    public void setShortName(String shortName) {
        this.shortName = shortName;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getLocaleName() {
        return localeName;
    }

    public void setLocaleName(String localeName) {
        this.localeName = localeName;
    }

    public String getSampleRateHertz() {
        return sampleRateHertz;
    }

    public void setSampleRateHertz(String sampleRateHertz) {
        this.sampleRateHertz = sampleRateHertz;
    }

    public String getVoiceType() {
        return voiceType;
    }

    public void setVoiceType(String voiceType) {
        this.voiceType = voiceType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
