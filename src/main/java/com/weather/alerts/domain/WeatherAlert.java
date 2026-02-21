package com.weather.alerts.domain;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import java.time.Instant;

@Entity
@Table(
    name = "weather_alerts",
    uniqueConstraints = @UniqueConstraint(columnNames = {"alertId"}),
    indexes = {
        @Index(name = "idx_collected_at", columnList = "collectedAt"),
        @Index(name = "idx_alert_id", columnList = "alertId"),
        @Index(name = "idx_severity", columnList = "severity"),
        @Index(name = "idx_event_type", columnList = "eventType")
    }
)
public class WeatherAlert {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String alertId;

    private String alertTitle;
    private String eventType;
    private String areaName;
    private String severity;
    private String certainty;
    private String urgency;
    private Instant startTime;
    private Instant expirationTime;

    @Column(length = 4000)
    private String description;

    private String sourceName;
    private String sourceUri;
    private String regionCode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    private String rawJson;

    @Column(nullable = false)
    private Instant collectedAt;

    protected WeatherAlert() {}

    private WeatherAlert(Builder builder) {
        this.alertId = builder.alertId;
        this.alertTitle = builder.alertTitle;
        this.eventType = builder.eventType;
        this.areaName = builder.areaName;
        this.severity = builder.severity;
        this.certainty = builder.certainty;
        this.urgency = builder.urgency;
        this.startTime = builder.startTime;
        this.expirationTime = builder.expirationTime;
        this.description = builder.description;
        this.sourceName = builder.sourceName;
        this.sourceUri = builder.sourceUri;
        this.regionCode = builder.regionCode;
        this.rawJson = builder.rawJson;
        this.collectedAt = builder.collectedAt;
    }

    public static Builder builder() { return new Builder(); }

    public Long getId() { return id; }
    public String getAlertId() { return alertId; }
    public String getAlertTitle() { return alertTitle; }
    public String getEventType() { return eventType; }
    public String getAreaName() { return areaName; }
    public String getSeverity() { return severity; }
    public String getCertainty() { return certainty; }
    public String getUrgency() { return urgency; }
    public Instant getStartTime() { return startTime; }
    public Instant getExpirationTime() { return expirationTime; }
    public String getDescription() { return description; }
    public String getSourceName() { return sourceName; }
    public String getSourceUri() { return sourceUri; }
    public String getRegionCode() { return regionCode; }
    public String getRawJson() { return rawJson; }
    public Instant getCollectedAt() { return collectedAt; }

    public static class Builder {
        private String alertId;
        private String alertTitle;
        private String eventType;
        private String areaName;
        private String severity;
        private String certainty;
        private String urgency;
        private Instant startTime;
        private Instant expirationTime;
        private String description;
        private String sourceName;
        private String sourceUri;
        private String regionCode;
        private String rawJson;
        private Instant collectedAt;

        public Builder alertId(String val) { alertId = val; return this; }
        public Builder alertTitle(String val) { alertTitle = val; return this; }
        public Builder eventType(String val) { eventType = val; return this; }
        public Builder areaName(String val) { areaName = val; return this; }
        public Builder severity(String val) { severity = val; return this; }
        public Builder certainty(String val) { certainty = val; return this; }
        public Builder urgency(String val) { urgency = val; return this; }
        public Builder startTime(Instant val) { startTime = val; return this; }
        public Builder expirationTime(Instant val) { expirationTime = val; return this; }
        public Builder description(String val) { description = val; return this; }
        public Builder sourceName(String val) { sourceName = val; return this; }
        public Builder sourceUri(String val) { sourceUri = val; return this; }
        public Builder regionCode(String val) { regionCode = val; return this; }
        public Builder rawJson(String val) { rawJson = val; return this; }
        public Builder collectedAt(Instant val) { collectedAt = val; return this; }

        public WeatherAlert build() { return new WeatherAlert(this); }
    }
}
