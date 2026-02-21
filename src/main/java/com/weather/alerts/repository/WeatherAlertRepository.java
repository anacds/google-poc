package com.weather.alerts.repository;

import com.weather.alerts.domain.WeatherAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Set;

public interface WeatherAlertRepository extends JpaRepository<WeatherAlert, Long> {

    @Query("SELECT w.alertId FROM WeatherAlert w WHERE w.alertId IN :ids")
    Set<String> findExistingAlertIds(@Param("ids") Set<String> ids);
}
