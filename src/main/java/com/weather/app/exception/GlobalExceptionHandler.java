package com.weather.app.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controller Advice handling exceptions across MVC views and REST API endpoints.
 */
@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handle City Not Found
     */
    @ExceptionHandler(CityNotFoundException.class)
    public Object handleCityNotFound(CityNotFoundException ex, HttpServletRequest request, Model model) {
        log.warn("City not found: {} for URI {}", ex.getMessage(), request.getRequestURI());

        if (isApiRequest(request)) {
            return buildJsonResponse(HttpStatus.NOT_FOUND, ex.getMessage());
        }

        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("status", 404);
        mav.addObject("error", "City Not Found");
        mav.addObject("message", ex.getMessage());
        mav.addObject("timestamp", LocalDateTime.now());
        return mav;
    }

    /**
     * Handle Invalid City Input
     */
    @ExceptionHandler(InvalidCityException.class)
    public Object handleInvalidCity(InvalidCityException ex, HttpServletRequest request) {
        log.warn("Invalid city input: {} for URI {}", ex.getMessage(), request.getRequestURI());

        if (isApiRequest(request)) {
            return buildJsonResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
        }

        ModelAndView mav = new ModelAndView("error/error");
        mav.addObject("status", 400);
        mav.addObject("error", "Invalid Search Request");
        mav.addObject("message", ex.getMessage());
        mav.addObject("timestamp", LocalDateTime.now());
        return mav;
    }

    /**
     * Handle External Weather API Failure
     */
    @ExceptionHandler(WeatherApiException.class)
    public Object handleWeatherApiException(WeatherApiException ex, HttpServletRequest request) {
        log.error("Weather API Exception: {}", ex.getMessage(), ex);

        if (isApiRequest(request)) {
            return buildJsonResponse(HttpStatus.SERVICE_UNAVAILABLE, ex.getMessage());
        }

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("status", 533);
        mav.addObject("error", "Weather API Service Unavailable");
        mav.addObject("message", ex.getMessage());
        mav.addObject("timestamp", LocalDateTime.now());
        return mav;
    }

    /**
     * Catch-all fallback for uncaught exceptions
     */
    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Object handleGenericException(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception occurred on URI {}: {}", request.getRequestURI(), ex.getMessage(), ex);

        if (isApiRequest(request)) {
            return buildJsonResponse(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected server error occurred.");
        }

        ModelAndView mav = new ModelAndView("error/500");
        mav.addObject("status", 500);
        mav.addObject("error", "Internal Server Error");
        mav.addObject("message", "Something went wrong while processing your weather request. Please try again.");
        mav.addObject("timestamp", LocalDateTime.now());
        return mav;
    }

    private boolean isApiRequest(HttpServletRequest request) {
        String uri = request.getRequestURI();
        String acceptHeader = request.getHeader("Accept");
        return (uri != null && uri.startsWith("/api/")) || (acceptHeader != null && acceptHeader.contains("application/json"));
    }

    private ResponseEntity<Map<String, Object>> buildJsonResponse(HttpStatus status, String message) {
        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", status.value());
        body.put("error", status.getReasonPhrase());
        body.put("message", message);
        return new ResponseEntity<>(body, status);
    }
}
