package com.weather.app.service;

import com.weather.app.client.MockWeatherDataSupplier;
import com.weather.app.client.OpenWeatherClient;
import com.weather.app.dto.WeatherResponseDto;
import com.weather.app.exception.InvalidCityException;
import com.weather.app.service.impl.WeatherServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WeatherServiceImplTest {

    @Mock
    private OpenWeatherClient openWeatherClient;

    private MockWeatherDataSupplier mockSupplier;
    private WeatherServiceImpl weatherService;

    @BeforeEach
    void setUp() {
        mockSupplier = new MockWeatherDataSupplier();
        weatherService = new WeatherServiceImpl(openWeatherClient, mockSupplier);
    }

    @Test
    @DisplayName("Should return mock weather when API is in demo mode")
    void getWeatherByCity_DemoMode() {
        when(openWeatherClient.getCurrentWeather(anyString())).thenReturn(null);

        WeatherResponseDto result = weatherService.getWeatherByCity("London", "C");

        assertNotNull(result);
        assertEquals("London", result.getCityName());
        assertEquals("C", result.getActiveUnit());
        assertTrue(result.isDemoData());
        assertFalse(result.getHourlyForecast().isEmpty());
        assertFalse(result.getDailyForecast().isEmpty());
    }

    @Test
    @DisplayName("Should throw InvalidCityException for blank city input")
    void validateCityInput_Blank() {
        assertThrows(InvalidCityException.class, () -> weatherService.validateCityInput(""));
        assertThrows(InvalidCityException.class, () -> weatherService.validateCityInput("   "));
    }

    @Test
    @DisplayName("Should throw InvalidCityException for special characters in city input")
    void validateCityInput_SpecialCharacters() {
        assertThrows(InvalidCityException.class, () -> weatherService.validateCityInput("<script>alert(1)</script>"));
        assertThrows(InvalidCityException.class, () -> weatherService.validateCityInput("City123#$%"));
    }
}
