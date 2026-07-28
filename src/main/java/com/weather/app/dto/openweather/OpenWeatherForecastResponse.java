package com.weather.app.dto.openweather;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Data Transfer Object mapping raw JSON response from OpenWeatherMap 5-Day / 3-Hour Forecast API.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class OpenWeatherForecastResponse {

    private String cod;
    private int message;
    private int cnt;
    private List<ForecastItem> list;
    private City city;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class ForecastItem {
        private long dt;
        private OpenWeatherCurrentResponse.Main main;
        private List<OpenWeatherCurrentResponse.Weather> weather;
        private OpenWeatherCurrentResponse.Clouds clouds;
        private OpenWeatherCurrentResponse.Wind wind;
        private int visibility;
        private double pop; // Probability of precipitation (0.0 to 1.0)
        @JsonProperty("dt_txt")
        private String dtTxt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class City {
        private long id;
        private String name;
        private OpenWeatherCurrentResponse.Coord coord;
        private String country;
        private long timezone;
        private long sunrise;
        private long sunset;
    }
}
