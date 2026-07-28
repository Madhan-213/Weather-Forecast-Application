package com.weather.app.exception;

/**
 * Exception thrown when city input fails validation (empty, special characters, length bounds).
 */
public class InvalidCityException extends RuntimeException {
    public InvalidCityException(String message) {
        super(message);
    }
}
