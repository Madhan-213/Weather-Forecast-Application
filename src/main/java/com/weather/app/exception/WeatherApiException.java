package com.weather.app.exception;

/**
 * Exception thrown when OpenWeatherMap API returns an error or fails to connect.
 */
public class WeatherApiException extends RuntimeException {
    public WeatherApiException(String message) {
        super(message);
    }

    public WeatherApiException(String message, Throwable cause) {
        super(message, cause);
    }
}
