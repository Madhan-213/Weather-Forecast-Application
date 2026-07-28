package com.weather.app.service;

import com.weather.app.dto.CitySuggestionDto;
import com.weather.app.dto.WeatherResponseDto;

import java.util.List;

/**
 * Service interface for weather operations.
 */
public interface WeatherService {

    /**
     * Get current weather and forecasts by city name.
     */
    WeatherResponseDto getWeatherByCity(String cityName, String unit);

    /**
     * Get current weather and forecasts by geolocation coordinates.
     */
    WeatherResponseDto getWeatherByCoordinates(double lat, double lon, String unit);

    /**
     * Get autocomplete suggestions for city search.
     */
    List<CitySuggestionDto> getCitySuggestions(String query);

    /**
     * Validate city input string.
     */
    void validateCityInput(String cityName);
}
