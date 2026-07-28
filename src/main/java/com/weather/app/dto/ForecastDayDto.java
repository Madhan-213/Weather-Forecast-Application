package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Daily forecast item DTO for the 5-day forecast section.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ForecastDayDto {
    private String date;           // e.g. "2026-07-28"
    private String dayOfWeek;      // e.g. "Tuesday", "Wed"
    private String shortDate;      // e.g. "Jul 28"
    private int minTempC;
    private int maxTempC;
    private int minTempF;
    private int maxTempF;
    private int humidity;
    private double windSpeedKmh;
    private double windSpeedMph;
    private String weatherMain;
    private String weatherDescription;
    private String iconCode;
    private String fontAwesomeIcon;
    private int popPercent;        // Max chance of rain on this day
    private String conditionClass; // CSS condition tag
}
