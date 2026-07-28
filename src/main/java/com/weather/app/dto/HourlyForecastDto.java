package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Hourly forecast item DTO.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HourlyForecastDto {
    private String time;          // e.g. "12:00 PM", "3:00 PM"
    private int tempC;
    private int tempF;
    private int feelsLikeC;
    private int feelsLikeF;
    private String weatherMain;
    private String weatherDescription;
    private String iconCode;
    private String fontAwesomeIcon;
    private int popPercent;       // Probability of Precipitation (0-100%)
    private double windSpeedKmh;
    private double windSpeedMph;
}
