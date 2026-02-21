package com.weather.alerts.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.util.Set;

@Configuration
@ConfigurationProperties(prefix = "weather.filter")
public class AlertFilterConfig {

    private Set<String> severities = Set.of("SEVERE", "EXTREME");
    private Set<String> certainties = Set.of("POSSIBLE", "LIKELY", "VERY_LIKELY", "OBSERVED");

    public Set<String> getSeverities() { return severities; }
    public void setSeverities(Set<String> severities) { this.severities = severities; }
    public Set<String> getCertainties() { return certainties; }
    public void setCertainties(Set<String> certainties) { this.certainties = certainties; }
}
