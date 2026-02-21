package com.weather.alerts.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record DataSourceDto(String publisher, String name, String authorityUri) {}
