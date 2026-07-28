package com.weather.app.controller;

import com.weather.app.dto.WeatherResponseDto;
import com.weather.app.service.WeatherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controller handling standard page navigation & Thymeleaf view rendering.
 */
@Slf4j
@Controller
@RequiredArgsConstructor
public class WeatherController {

    private final WeatherService weatherService;

    /**
     * Home Page landing route. Default city: London or Bangalore.
     */
    @GetMapping("/")
    public String index(
            @RequestParam(name = "city", required = false, defaultValue = "Bangalore") String city,
            @RequestParam(name = "unit", required = false, defaultValue = "C") String unit,
            Model model) {

        log.info("GET / - Requested city: '{}', unit: '{}'", city, unit);

        WeatherResponseDto weatherData = weatherService.getWeatherByCity(city, unit);
        model.addAttribute("weather", weatherData);
        model.addAttribute("activeCity", weatherData.getCityName());
        model.addAttribute("activeUnit", weatherData.getActiveUnit());
        return "index";
    }

    /**
     * Search Weather route with specific query parameters.
     */
    @GetMapping("/weather")
    public String getWeather(
            @RequestParam(name = "city", required = false, defaultValue = "Bangalore") String city,
            @RequestParam(name = "unit", required = false, defaultValue = "C") String unit,
            Model model) {

        log.info("GET /weather - Search request city: '{}', unit: '{}'", city, unit);

        WeatherResponseDto weatherData = weatherService.getWeatherByCity(city, unit);
        model.addAttribute("weather", weatherData);
        model.addAttribute("activeCity", weatherData.getCityName());
        model.addAttribute("activeUnit", weatherData.getActiveUnit());
        return "index";
    }

    /**
     * About Page route.
     */
    @GetMapping("/about")
    public String about(Model model) {
        model.addAttribute("activePage", "about");
        return "about";
    }

    /**
     * Contact Page route.
     */
    @GetMapping("/contact")
    public String contact(Model model) {
        model.addAttribute("activePage", "contact");
        return "contact";
    }
}
