package com.weather.alerts.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PublicAlertsResponse(
        List<AlertDto> weatherAlerts,
        String regionCode
) {
    public boolean hasAlerts() {
        return weatherAlerts != null && !weatherAlerts.isEmpty();
    }
}
