package com.weather.alerts.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AlertDto(
        String alertId,
        LocalizedTextDto alertTitle,
        String eventType,
        String areaName,
        String polygon,
        String description,
        String severity,
        String certainty,
        String urgency,
        List<String> instruction,
        List<SafetyRecommendationDto> safetyRecommendations,
        String timezoneOffset,
        String startTime,
        String expirationTime,
        DataSourceDto dataSource,
        String regionCode
) {}
