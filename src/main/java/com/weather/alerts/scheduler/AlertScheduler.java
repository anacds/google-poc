package com.weather.alerts.scheduler;

import com.weather.alerts.service.AlertCollectorService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AlertScheduler {

    private static final Logger log = LoggerFactory.getLogger(AlertScheduler.class);

    private final AlertCollectorService collectorService;

    public AlertScheduler(AlertCollectorService collectorService) {
        this.collectorService = collectorService;
    }

    @Scheduled(
        fixedRateString = "${weather.poll-interval-minutes}",
        timeUnit = java.util.concurrent.TimeUnit.MINUTES,
        initialDelay = 0
    )
    public void pollAlerts() {
        try {
            int saved = collectorService.collectAndSave();
            log.info("Ciclo de coleta concluído: {} alertas persistidos", saved);
        } catch (Exception e) {
            log.error("Erro no ciclo de coleta: {}", e.getMessage(), e);
        }
    }
}
