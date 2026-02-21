package com.weather.alerts.controller;

import com.weather.alerts.domain.WeatherAlert;
import com.weather.alerts.repository.WeatherAlertRepository;
import com.weather.alerts.service.AlertCollectorService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertCollectorService collectorService;
    private final WeatherAlertRepository repository;

    public AlertController(AlertCollectorService collectorService,
                           WeatherAlertRepository repository) {
        this.collectorService = collectorService;
        this.repository = repository;
    }

    @PostMapping("/collect")
    public ResponseEntity<Map<String, Object>> collect() {
        int saved = collectorService.collectAndSave();
        return ResponseEntity.ok(Map.of(
                "message", "Coleta finalizada",
                "alertsSaved", saved
        ));
    }

    @GetMapping
    public ResponseEntity<List<WeatherAlert>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        var pageable = PageRequest.of(page, size, Sort.by("collectedAt").descending());
        return ResponseEntity.ok(repository.findAll(pageable).getContent());
    }
}
