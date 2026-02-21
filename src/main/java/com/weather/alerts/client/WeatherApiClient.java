package com.weather.alerts.client;

import com.weather.alerts.client.dto.AlertDto;
import com.weather.alerts.client.dto.PublicAlertsResponse;
import com.weather.alerts.config.BrazilGridPoints.QueryPoint;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.*;

@Component
public class WeatherApiClient {

    private static final Logger log = LoggerFactory.getLogger(WeatherApiClient.class);
    private static final String BASE_URL = "https://weather.googleapis.com/v1/publicAlerts:lookup";
    private static final long REQUEST_DELAY_MS = 150;

    private final RestTemplate restTemplate;
    private final String apiKey;

    public WeatherApiClient(RestTemplate restTemplate,
                            @Value("${weather.api-key}") String apiKey) {
        this.restTemplate = restTemplate;
        this.apiKey = apiKey;
    }

    public List<AlertDto> fetchAlerts(QueryPoint point) {
        String url = UriComponentsBuilder.fromHttpUrl(BASE_URL)
                .queryParam("key", apiKey)
                .queryParam("location.latitude", point.latitude())
                .queryParam("location.longitude", point.longitude())
                .queryParam("languageCode", "pt-BR")
                .toUriString();

        try {
            PublicAlertsResponse response = restTemplate.getForObject(url, PublicAlertsResponse.class);

            if (response != null && response.hasAlerts()) {
                log.info("{} alerta(s) em {}", response.weatherAlerts().size(), point.label());
                return response.weatherAlerts();
            }

            log.debug("Sem alertas para {}", point.label());
        } catch (HttpClientErrorException.NotFound e) {
            log.debug("Localização sem cobertura: {}", point.label());
        } catch (HttpServerErrorException e) {
            log.warn("Erro temporário ao consultar {} (HTTP {})", point.label(), e.getStatusCode().value());
        } catch (RestClientException e) {
            log.error("Erro ao consultar {}: {}", point.label(), e.getMessage());
        }

        return Collections.emptyList();
    }

    public Map<String, AlertDto> fetchAllDeduplicated(List<QueryPoint> points) {
        Map<String, AlertDto> unique = new LinkedHashMap<>();

        for (QueryPoint point : points) {
            for (AlertDto alert : fetchAlerts(point)) {
                if (alert.alertId() != null) {
                    unique.putIfAbsent(alert.alertId(), alert);
                }
            }
            try {
                Thread.sleep(REQUEST_DELAY_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        log.info("Total de alertas únicos coletados: {}", unique.size());
        return unique;
    }
}
