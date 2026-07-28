package com.weather.app.exception;

/**
 * Exception thrown when requested city is not found by API or search.
 */
public class CityNotFoundException extends RuntimeException {
    public CityNotFoundException(String message) {
        super(message);
    }
}
