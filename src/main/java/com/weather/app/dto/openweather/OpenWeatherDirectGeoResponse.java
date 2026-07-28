package com.weather.app.dto.openweather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object mapping item in response from OpenWeatherMap Direct Geocoding API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenWeatherDirectGeoResponse {

    private String name;
    private double lat;
    private double lon;
    private String country;
    private String state;
}
