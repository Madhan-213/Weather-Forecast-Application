package com.weather.app.util;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WeatherUtilsTest {

    @Test
    @DisplayName("Celsius to Fahrenheit conversion test")
    void celsiusToFahrenheit() {
        assertEquals(32, WeatherUtils.celsiusToFahrenheit(0));
        assertEquals(68, WeatherUtils.celsiusToFahrenheit(20));
        assertEquals(212, WeatherUtils.celsiusToFahrenheit(100));
        assertEquals(-40, WeatherUtils.celsiusToFahrenheit(-40));
    }

    @Test
    @DisplayName("Degrees to compass direction test")
    void degreesToCompassDirection() {
        assertEquals("N", WeatherUtils.degreesToCompassDirection(0));
        assertEquals("E", WeatherUtils.degreesToCompassDirection(90));
        assertEquals("S", WeatherUtils.degreesToCompassDirection(180));
        assertEquals("W", WeatherUtils.degreesToCompassDirection(270));
    }

    @Test
    @DisplayName("Background theme mapping test")
    void getBackgroundTheme() {
        assertEquals("sunny", WeatherUtils.getBackgroundTheme("Clear", "01d"));
        assertEquals("night", WeatherUtils.getBackgroundTheme("Clear", "01n"));
        assertEquals("rainy", WeatherUtils.getBackgroundTheme("Rain", "10d"));
        assertEquals("snowy", WeatherUtils.getBackgroundTheme("Snow", "13d"));
        assertEquals("thunderstorm", WeatherUtils.getBackgroundTheme("Thunderstorm", "11d"));
    }
}
