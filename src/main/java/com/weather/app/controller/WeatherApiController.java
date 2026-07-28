package com.weather.app.controller;

import com.weather.app.dto.CitySuggestionDto;
import com.weather.app.dto.WeatherResponseDto;
import com.weather.app.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST API Controller providing JSON endpoints for AJAX operations (autocomplete, location auto-detect, unit toggle).
 */
@Slf4j
@RestController
@RequestMapping("/api/weather")
@RequiredArgsConstructor
public class WeatherApiController {

    private final WeatherService weatherService;

    /**
     * Get Current Weather & Forecast by City Name.
     */
    @GetMapping("/current")
    public ResponseEntity<WeatherResponseDto> getCurrentWeather(
            @RequestParam(name = "city", defaultValue = "Bangalore") String city,
            @RequestParam(name = "unit", defaultValue = "C") String unit) {

        log.info("REST GET /api/weather/current - city: '{}', unit: '{}'", city, unit);
        WeatherResponseDto response = weatherService.getWeatherByCity(city, unit);
        return ResponseEntity.ok(response);
    }

    /**
     * Get Weather by Geolocation Coordinates (lat, lon).
     */
    @GetMapping("/location")
    public ResponseEntity<WeatherResponseDto> getWeatherByLocation(
            @RequestParam(name = "lat") double lat,
            @RequestParam(name = "lon") double lon,
            @RequestParam(name = "unit", defaultValue = "C") String unit) {

        log.info("REST GET /api/weather/location - lat: {}, lon: {}, unit: '{}'", lat, lon, unit);
        WeatherResponseDto response = weatherService.getWeatherByCoordinates(lat, lon, unit);
        return ResponseEntity.ok(response);
    }

    /**
     * Get Autocomplete City Suggestions for Live Search.
     */
    @GetMapping("/suggestions")
    public ResponseEntity<List<CitySuggestionDto>> getSuggestions(@RequestParam(name = "query") String query) {
        log.debug("REST GET /api/weather/suggestions - query: '{}'", query);
        List<CitySuggestionDto> suggestions = weatherService.getCitySuggestions(query);
        return ResponseEntity.ok(suggestions);
    }
}
