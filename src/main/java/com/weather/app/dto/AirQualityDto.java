package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Clean Air Quality DTO exposed to frontend.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AirQualityDto {
    private int index;           // 1 to 5 scale
    private String status;       // Good, Fair, Moderate, Poor, Very Poor
    private String badgeClass;   // Bootstrap / CSS badge color class
    private double pm25;
    private double pm10;
    private double o3;
    private double no2;
    private String advice;       // Health recommendation based on AQI
}
