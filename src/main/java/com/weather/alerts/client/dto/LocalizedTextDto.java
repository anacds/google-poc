package com.weather.alerts.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LocalizedTextDto(String text, String languageCode) {

    public String textOrEmpty() {
        return text != null ? text : "";
    }
}
