package com.weather.app.client;

import com.weather.app.dto.openweather.*;
import com.weather.app.exception.CityNotFoundException;
import com.weather.app.exception.WeatherApiException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Client for invoking external OpenWeatherMap REST APIs.
 */
@Slf4j
@Component
public class OpenWeatherClient {

    private final RestTemplate restTemplate;
    private final MockWeatherDataSupplier mockSupplier;

    @Value("${openweather.api.key:demo}")
    private String apiKey;

    @Value("${openweather.api.base-url:https://api.openweathermap.org/data/2.5}")
    private String baseUrl;

    @Value("${openweather.api.geo-url:https://api.openweathermap.org/geo/1.0}")
    private String geoUrl;

    public OpenWeatherClient(RestTemplate restTemplate, MockWeatherDataSupplier mockSupplier) {
        this.restTemplate = restTemplate;
        this.mockSupplier = mockSupplier;
    }

    public boolean isDemoMode() {
        return apiKey == null || apiKey.isBlank() || "demo".equalsIgnoreCase(apiKey.trim()) || "YOUR_API_KEY_HERE".equalsIgnoreCase(apiKey.trim());
    }

    /**
     * Fetch raw current weather data from OpenWeatherMap API.
     */
    public OpenWeatherCurrentResponse getCurrentWeather(String cityName) {
        if (isDemoMode()) {
            log.info("API key is set to demo mode. Returning mock current weather for city: {}", cityName);
            return null;
        }

        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/weather")
                .queryParam("q", cityName)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();

        log.debug("Executing OpenWeather API request: GET {}", url.replaceAll("appid=[^&]+", "appid=***"));

        try {
            return restTemplate.getForObject(url, OpenWeatherCurrentResponse.class);
        } catch (HttpClientErrorException.NotFound ex) {
            log.warn("City not found via OpenWeather API: {}", cityName);
            throw new CityNotFoundException("City '" + cityName + "' was not found. Please check spelling.");
        } catch (HttpClientErrorException ex) {
            log.error("HTTP error during OpenWeather API call for city {}: status {}", cityName, ex.getStatusCode());
            if (ex.getStatusCode() == HttpStatus.UNAUTHORIZED) {
                log.warn("Invalid OpenWeather API Key. Falling back to Demo Data Engine.");
                return null;
            }
            throw new WeatherApiException("Failed to fetch weather data: " + ex.getStatusText());
        } catch (RestClientException ex) {
            log.error("Network or timeout error calling OpenWeather API: {}", ex.getMessage());
            return null; // Triggers fallback to mock data
        }
    }

    /**
     * Fetch raw 5-day / 3-hour forecast data from OpenWeatherMap API.
     */
    public OpenWeatherForecastResponse getForecast(String cityName) {
        if (isDemoMode()) {
            return null;
        }

        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/forecast")
                .queryParam("q", cityName)
                .queryParam("appid", apiKey)
                .queryParam("units", "metric")
                .toUriString();

        try {
            return restTemplate.getForObject(url, OpenWeatherForecastResponse.class);
        } catch (Exception ex) {
            log.warn("Error fetching forecast for city {}: {}", cityName, ex.getMessage());
            return null;
        }
    }

    /**
     * Fetch raw Air Pollution data from OpenWeatherMap API by lat/lon.
     */
    public OpenWeatherAirPollutionResponse getAirPollution(double lat, double lon) {
        if (isDemoMode()) {
            return null;
        }

        String url = UriComponentsBuilder.fromHttpUrl(baseUrl + "/air_pollution")
                .queryParam("lat", lat)
                .queryParam("lon", lon)
                .queryParam("appid", apiKey)
                .toUriString();

        try {
            return restTemplate.getForObject(url, OpenWeatherAirPollutionResponse.class);
        } catch (Exception ex) {
            log.warn("Error fetching air pollution data for lat={}, lon={}: {}", lat, lon, ex.getMessage());
            return null;
        }
    }

    /**
     * Fetch direct geocoding city suggestions.
     */
    public List<OpenWeatherDirectGeoResponse> getCitySuggestions(String query) {
        if (isDemoMode()) {
            return Collections.emptyList();
        }

        String url = UriComponentsBuilder.fromHttpUrl(geoUrl + "/direct")
                .queryParam("q", query)
                .queryParam("limit", 5)
                .queryParam("appid", apiKey)
                .toUriString();

        try {
            OpenWeatherDirectGeoResponse[] results = restTemplate.getForObject(url, OpenWeatherDirectGeoResponse[].class);
            return results != null ? Arrays.asList(results) : Collections.emptyList();
        } catch (Exception ex) {
            log.warn("Error fetching geo suggestions for query {}: {}", query, ex.getMessage());
            return Collections.emptyList();
        }
    }
}
