package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Weather Alert DTO for critical weather warnings.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherAlertDto {
    private String title;
    private String severity; // "info", "warning", "danger"
    private String description;
    private String effectiveTime;
}
