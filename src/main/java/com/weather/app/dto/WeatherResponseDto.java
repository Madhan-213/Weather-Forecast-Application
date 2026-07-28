package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Primary Unified Weather Response DTO consumed by the UI views and REST APIs.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WeatherResponseDto {

    // Location Info
    private String cityName;
    private String countryName;
    private String countryCode;
    private double latitude;
    private double longitude;

    // Current Weather Core Metrics
    private int tempC;
    private int tempF;
    private int feelsLikeC;
    private int feelsLikeF;
    private int minTempC;
    private int maxTempC;
    private int minTempF;
    private int maxTempF;

    private int humidity;             // %
    private int pressure;             // hPa
    private double windSpeedKmh;      // km/h
    private double windSpeedMph;      // mph
    private int windDegree;           // degrees 0-360
    private String windDirectionText; // N, NE, E, SE, S, SW, W, NW
    private double visibilityKm;      // km
    private int cloudinessPercent;    // %

    // Conditions & Icons
    private String weatherMain;        // Clear, Rain, Clouds, Snow, Thunderstorm, Mist, Drizzle
    private String weatherDescription; // e.g. "light rain", "clear sky"
    private String iconCode;           // e.g. "01d", "10n"
    private String fontAwesomeIcon;    // e.g. "fa-sun", "fa-cloud-rain"
    private String backgroundTheme;    // "sunny", "rainy", "cloudy", "snowy", "thunderstorm", "night", "mist"

    // Time & Solar Calculations
    private String lastUpdatedTime;   // e.g. "08:30 AM"
    private String currentDate;       // e.g. "Monday, Jul 27, 2026"
    private String sunriseTime;       // e.g. "06:05 AM"
    private String sunsetTime;        // e.g. "06:45 PM"
    private int daylightProgressPercent; // 0 to 100% arc
    private boolean isDaytime;

    // Advanced Metrics
    private double uvIndex;           // 0 - 11+
    private String uvCategory;        // Low, Moderate, High, Very High, Extreme
    private AirQualityDto airQuality;
    private String recommendation;    // Friendly advice like "Perfect day for outdoor activities" or "Don't forget your umbrella"

    // Forecasts & Alerts
    private List<HourlyForecastDto> hourlyForecast;
    private List<ForecastDayDto> dailyForecast;
    private List<WeatherAlertDto> alerts;

    // Metadata
    private boolean isDemoData;
    private String activeUnit;        // "C" or "F"
}
