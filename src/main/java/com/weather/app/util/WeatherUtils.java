package com.weather.app.util;

import com.weather.app.dto.AirQualityDto;

/**
 * Utility functions for weather unit conversions, icon mapping, wind direction calculation, and background theme matching.
 */
public class WeatherUtils {

    /**
     * Convert Celsius to Fahrenheit: (C * 9/5) + 32
     */
    public static int celsiusToFahrenheit(double celsius) {
        return (int) Math.round((celsius * 9.0 / 5.0) + 32.0);
    }

    /**
     * Convert m/s wind speed to km/h: speed * 3.6
     */
    public static double msToKmh(double msSpeed) {
        return Math.round(msSpeed * 3.6 * 10.0) / 10.0;
    }

    /**
     * Convert km/h to mph: kmh / 1.60934
     */
    public static double kmhToMph(double kmhSpeed) {
        return Math.round((kmhSpeed / 1.60934) * 10.0) / 10.0;
    }

    /**
     * Convert wind angle in degrees (0-360) to compass direction text (N, NE, E, SE, S, SW, W, NW).
     */
    public static String degreesToCompassDirection(int degree) {
        String[] directions = {"N", "NNE", "NE", "ENE", "E", "ESE", "SE", "SSE", "S", "SSW", "SW", "WSW", "W", "WNW", "NW", "NNW"};
        int index = (int) Math.floor(((degree % 360) / 22.5) + 0.5) % 16;
        return directions[index];
    }

    /**
     * Map weather condition string & icon code to background theme category.
     * Return options: "sunny", "rainy", "cloudy", "snowy", "thunderstorm", "night", "mist"
     */
    public static String getBackgroundTheme(String mainCondition, String iconCode) {
        if (iconCode != null && iconCode.endsWith("n")) {
            if ("Rain".equalsIgnoreCase(mainCondition) || "Drizzle".equalsIgnoreCase(mainCondition)) {
                return "rainy";
            }
            if ("Thunderstorm".equalsIgnoreCase(mainCondition)) {
                return "thunderstorm";
            }
            if ("Snow".equalsIgnoreCase(mainCondition)) {
                return "snowy";
            }
            return "night";
        }

        if (mainCondition == null) return "sunny";

        switch (mainCondition.toLowerCase()) {
            case "thunderstorm":
                return "thunderstorm";
            case "drizzle":
            case "rain":
                return "rainy";
            case "snow":
                return "snowy";
            case "clouds":
                return "cloudy";
            case "mist":
            case "smoke":
            case "haze":
            case "dust":
            case "fog":
            case "sand":
            case "ash":
            case "squall":
            case "tornado":
                return "mist";
            case "clear":
            default:
                return "sunny";
        }
    }

    /**
     * Map weather condition and icon code to FontAwesome icon class name.
     */
    public static String getFontAwesomeIcon(String mainCondition, String iconCode) {
        boolean isNight = iconCode != null && iconCode.endsWith("n");

        if (mainCondition == null) return isNight ? "fa-moon" : "fa-sun";

        switch (mainCondition.toLowerCase()) {
            case "clear":
                return isNight ? "fa-moon" : "fa-sun";
            case "clouds":
                return isNight ? "fa-cloud-moon" : "fa-cloud-sun";
            case "rain":
            case "drizzle":
                return "fa-cloud-showers-heavy";
            case "thunderstorm":
                return "fa-bolt-lightning";
            case "snow":
                return "fa-snowflake";
            case "mist":
            case "fog":
            case "haze":
                return "fa-smog";
            default:
                return isNight ? "fa-cloud-moon" : "fa-cloud-sun";
        }
    }

    /**
     * Map Air Quality Index number (1 to 5) to human friendly status and CSS badge.
     */
    public static AirQualityDto buildAirQualityDto(int aqi, double pm25, double pm10, double o3, double no2) {
        String status;
        String badgeClass;
        String advice;

        switch (aqi) {
            case 1:
                status = "Good";
                badgeClass = "bg-success";
                advice = "Air quality is considered satisfactory. Air pollution poses little or no risk.";
                break;
            case 2:
                status = "Fair";
                badgeClass = "bg-info";
                advice = "Air quality is acceptable. Sensitive individuals should consider limiting outdoor exertion.";
                break;
            case 3:
                status = "Moderate";
                badgeClass = "bg-warning text-dark";
                advice = "Members of sensitive groups may experience health effects. General public unlikely to be affected.";
                break;
            case 4:
                status = "Poor";
                badgeClass = "bg-danger";
                advice = "Everyone may begin to experience health effects. Reduce heavy outdoor activities.";
                break;
            case 5:
            default:
                status = "Very Poor";
                badgeClass = "bg-dark text-danger border border-danger";
                advice = "Health warning of emergency conditions. Avoid all outdoor activities.";
                break;
        }

        return AirQualityDto.builder()
                .index(aqi)
                .status(status)
                .badgeClass(badgeClass)
                .pm25(pm25)
                .pm10(pm10)
                .o3(o3)
                .no2(no2)
                .advice(advice)
                .build();
    }

    /**
     * Derive UV Category string based on UV index number.
     */
    public static String getUvCategory(double uvIndex) {
        if (uvIndex < 3.0) return "Low";
        if (uvIndex < 6.0) return "Moderate";
        if (uvIndex < 8.0) return "High";
        if (uvIndex < 11.0) return "Very High";
        return "Extreme";
    }

    /**
     * Generate friendly weather recommendation based on current condition, temperature, and UV.
     */
    public static String generateRecommendation(String mainCondition, double tempC, double uvIndex) {
        if ("Rain".equalsIgnoreCase(mainCondition) || "Drizzle".equalsIgnoreCase(mainCondition) || "Thunderstorm".equalsIgnoreCase(mainCondition)) {
            return "Rainy weather expected today. Don't forget your umbrella and raincoat!";
        }
        if ("Snow".equalsIgnoreCase(mainCondition)) {
            return "Snowy conditions ahead! Bundle up in warm layers and watch for icy walkways.";
        }
        if (tempC >= 32.0) {
            return "High heat advisory! Stay hydrated in air-conditioned spaces and drink water.";
        }
        if (tempC <= 5.0) {
            return "Chilly weather outside! Wear a heavy coat, scarf, and warm gloves.";
        }
        if (uvIndex >= 6.0) {
            return "Strong UV rays present! Wear sunglasses and apply SPF 30+ sunscreen before stepping out.";
        }
        return "Pleasant weather conditions. Perfect time for outdoor walks and outdoor activities!";
    }
}
