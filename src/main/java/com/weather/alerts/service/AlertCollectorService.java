package com.weather.alerts.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.weather.alerts.client.WeatherApiClient;
import com.weather.alerts.client.dto.AlertDto;
import com.weather.alerts.config.AlertFilterConfig;
import com.weather.alerts.config.BrazilGridPoints;
import com.weather.alerts.domain.WeatherAlert;
import com.weather.alerts.repository.WeatherAlertRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AlertCollectorService {

    private static final Logger log = LoggerFactory.getLogger(AlertCollectorService.class);

    private final WeatherApiClient apiClient;
    private final WeatherAlertRepository repository;
    private final ObjectMapper objectMapper;
    private final AlertFilterConfig filterConfig;

    public AlertCollectorService(WeatherApiClient apiClient,
                                 WeatherAlertRepository repository,
                                 ObjectMapper objectMapper,
                                 AlertFilterConfig filterConfig) {
        this.apiClient = apiClient;
        this.repository = repository;
        this.objectMapper = objectMapper;
        this.filterConfig = filterConfig;
    }

    @Transactional
    public int collectAndSave() {
        log.info("Iniciando coleta de alertas para {} pontos...", BrazilGridPoints.ALL.size());

        Map<String, AlertDto> allAlerts = apiClient.fetchAllDeduplicated(BrazilGridPoints.ALL);

        Map<String, AlertDto> alerts = allAlerts.entrySet().stream()
                .filter(e -> matchesFilters(e.getValue()))
                .collect(java.util.stream.Collectors.toMap(
                        Map.Entry::getKey, Map.Entry::getValue, (a, b) -> a, LinkedHashMap::new));

        int filtered = allAlerts.size() - alerts.size();
        if (filtered > 0) {
            log.info("{} alerta(s) descartado(s) por não atender aos filtros (severity={}, certainty={})",
                    filtered, filterConfig.getSeverities(), filterConfig.getCertainties());
        }

        if (alerts.isEmpty()) {
            log.info("Nenhum alerta relevante encontrado nesta coleta");
            return 0;
        }

        Set<String> existingIds = repository.findExistingAlertIds(alerts.keySet());
        if (!existingIds.isEmpty()) {
            log.info("{} alerta(s) já existente(s) no banco, ignorando", existingIds.size());
        }

        Instant collectedAt = Instant.now();
        List<WeatherAlert> newAlerts = alerts.entrySet().stream()
                .filter(e -> !existingIds.contains(e.getKey()))
                .map(e -> toEntity(e.getValue(), collectedAt))
                .toList();

        if (newAlerts.isEmpty()) {
            log.info("Nenhum alerta novo nesta coleta");
            return 0;
        }

        List<WeatherAlert> saved = repository.saveAll(newAlerts);
        log.info("Coleta finalizada: {} coletados, {} já existentes, {} novos salvos",
                alerts.size(), existingIds.size(), saved.size());
        return saved.size();
    }

    private WeatherAlert toEntity(AlertDto dto, Instant collectedAt) {
        return WeatherAlert.builder()
                .alertId(dto.alertId())
                .alertTitle(dto.alertTitle() != null ? dto.alertTitle().textOrEmpty() : null)
                .eventType(dto.eventType())
                .areaName(dto.areaName())
                .severity(dto.severity())
                .certainty(dto.certainty())
                .urgency(dto.urgency())
                .startTime(parseInstant(dto.startTime()))
                .expirationTime(parseInstant(dto.expirationTime()))
                .description(dto.description())
                .sourceName(dto.dataSource() != null ? dto.dataSource().name() : null)
                .sourceUri(dto.dataSource() != null ? dto.dataSource().authorityUri() : null)
                .regionCode(dto.regionCode())
                .rawJson(toJson(dto))
                .collectedAt(collectedAt)
                .build();
    }

    private boolean matchesFilters(AlertDto dto) {
        boolean severityOk = dto.severity() == null
                || filterConfig.getSeverities().contains(dto.severity());
        boolean certaintyOk = dto.certainty() == null
                || filterConfig.getCertainties().contains(dto.certainty());
        return severityOk && certaintyOk;
    }

    private Instant parseInstant(String timestamp) {
        if (timestamp == null || timestamp.isBlank()) return null;
        try {
            return OffsetDateTime.parse(timestamp, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toInstant();
        } catch (DateTimeParseException e) {
            try {
                return Instant.parse(timestamp);
            } catch (DateTimeParseException e2) {
                log.warn("Timestamp não reconhecido: {}", timestamp);
                return null;
            }
        }
    }

    private String toJson(AlertDto dto) {
        try {
            return objectMapper.writeValueAsString(dto);
        } catch (JsonProcessingException e) {
            log.warn("Erro ao serializar alerta: {}", e.getMessage());
            return "{}";
        }
    }
}
