package com.weather.app.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * City suggestion item for AJAX search autocomplete.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CitySuggestionDto {
    private String name;
    private String country;
    private String state;
    private double lat;
    private double lon;
    private String displayName; // "London, GB" or "Bangalore, KA, IN"
}
