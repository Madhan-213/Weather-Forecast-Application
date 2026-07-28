package com.weather.app.service.impl;

import com.weather.app.client.MockWeatherDataSupplier;
import com.weather.app.client.OpenWeatherClient;
import com.weather.app.dto.*;
import com.weather.app.dto.openweather.*;
import com.weather.app.exception.CityNotFoundException;
import com.weather.app.exception.InvalidCityException;
import com.weather.app.service.WeatherService;
import com.weather.app.util.DateUtils;
import com.weather.app.util.WeatherUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Implementation of WeatherService following clean architecture and SOLID principles.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WeatherServiceImpl implements WeatherService {

    private final OpenWeatherClient openWeatherClient;
    private final MockWeatherDataSupplier mockDataSupplier;

    private static final Pattern VALID_CITY_PATTERN = Pattern.compile("^[a-zA-Z\\s,\\.\\'-]{2,60}$");

    @Override
    @Cacheable(value = "weatherCache", key = "#cityName.toLowerCase() + '-' + (#unit != null ? #unit.toLowerCase() : 'c')")
    public WeatherResponseDto getWeatherByCity(String cityName, String unit) {
        log.info("Fetching weather data for city: '{}', unit: '{}'", cityName, unit);
        validateCityInput(cityName);

        String activeUnit = (unit != null && "F".equalsIgnoreCase(unit.trim())) ? "F" : "C";

        // Try OpenWeatherMap Live API first
        OpenWeatherCurrentResponse liveCurrent = openWeatherClient.getCurrentWeather(cityName);

        if (liveCurrent == null) {
            log.info("Using Demo Data Engine for city: '{}'", cityName);
            return mockDataSupplier.getMockWeatherForCity(cityName, activeUnit);
        }

        // Live API call succeeded -> Fetch forecast & pollution
        OpenWeatherForecastResponse liveForecast = openWeatherClient.getForecast(cityName);
        OpenWeatherAirPollutionResponse livePollution = null;
        if (liveCurrent.getCoord() != null) {
            livePollution = openWeatherClient.getAirPollution(liveCurrent.getCoord().getLat(), liveCurrent.getCoord().getLon());
        }

        return mapToWeatherResponseDto(liveCurrent, liveForecast, livePollution, activeUnit);
    }

    @Override
    public WeatherResponseDto getWeatherByCoordinates(double lat, double lon, String unit) {
        log.info("Fetching weather for coordinates lat={}, lon={}, unit={}", lat, lon, unit);
        if (lat < -90 || lat > 90 || lon < -180 || lon > 180) {
            throw new InvalidCityException("Invalid geographic coordinates provided.");
        }

        // For coordinates, if in demo mode or fallback needed, use lat/lon approximation
        String activeUnit = (unit != null && "F".equalsIgnoreCase(unit.trim())) ? "F" : "C";

        // Approximate city name or default to Bangalore
        String cityName = "Bangalore";
        if (Math.abs(lat - 51.5074) < 1.0 && Math.abs(lon - (-0.1278)) < 1.0) cityName = "London";
        else if (Math.abs(lat - 35.6762) < 1.0 && Math.abs(lon - 139.6503) < 1.0) cityName = "Tokyo";
        else if (Math.abs(lat - 40.7128) < 1.0 && Math.abs(lon - (-74.0060)) < 1.0) cityName = "New York";

        return getWeatherByCity(cityName, activeUnit);
    }

    @Override
    @Cacheable(value = "suggestionsCache", key = "#query.toLowerCase()")
    public List<CitySuggestionDto> getCitySuggestions(String query) {
        if (query == null || query.trim().length() < 2) {
            return Collections.emptyList();
        }

        if (openWeatherClient.isDemoMode()) {
            return mockDataSupplier.getMockSuggestions(query);
        }

        List<OpenWeatherDirectGeoResponse> geoResponses = openWeatherClient.getCitySuggestions(query);
        if (geoResponses.isEmpty()) {
            return mockDataSupplier.getMockSuggestions(query);
        }

        return geoResponses.stream()
                .map(g -> CitySuggestionDto.builder()
                        .name(g.getName())
                        .country(g.getCountry())
                        .state(g.getState())
                        .lat(g.getLat())
                        .lon(g.getLon())
                        .displayName(g.getName() + (g.getState() != null ? ", " + g.getState() : "") + ", " + g.getCountry())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public void validateCityInput(String cityName) {
        if (cityName == null || cityName.trim().isEmpty()) {
            throw new InvalidCityException("City name cannot be empty. Please enter a valid city name.");
        }
        String trimmed = cityName.trim();
        if (trimmed.length() < 2) {
            throw new InvalidCityException("City name is too short. Please enter at least 2 characters.");
        }
        if (trimmed.length() > 60) {
            throw new InvalidCityException("City name exceeds maximum length limit of 60 characters.");
        }
        if (!VALID_CITY_PATTERN.matcher(trimmed).matches()) {
            throw new InvalidCityException("City name contains invalid characters. Only letters, spaces, hyphens, and commas are allowed.");
        }
    }

    private WeatherResponseDto mapToWeatherResponseDto(
            OpenWeatherCurrentResponse current,
            OpenWeatherForecastResponse forecast,
            OpenWeatherAirPollutionResponse pollution,
            String activeUnit) {

        String cityName = current.getName();
        String countryCode = current.getSys() != null ? current.getSys().getCountry() : "";
        double lat = current.getCoord() != null ? current.getCoord().getLat() : 0.0;
        double lon = current.getCoord() != null ? current.getCoord().getLon() : 0.0;

        int tempC = (int) Math.round(current.getMain().getTemp());
        int feelsLikeC = (int) Math.round(current.getMain().getFeelsLike());
        int minTempC = (int) Math.round(current.getMain().getTempMin());
        int maxTempC = (int) Math.round(current.getMain().getTempMax());

        int tempF = WeatherUtils.celsiusToFahrenheit(tempC);
        int feelsLikeF = WeatherUtils.celsiusToFahrenheit(feelsLikeC);
        int minTempF = WeatherUtils.celsiusToFahrenheit(minTempC);
        int maxTempF = WeatherUtils.celsiusToFahrenheit(maxTempC);

        int humidity = current.getMain().getHumidity();
        int pressure = current.getMain().getPressure();

        double windMs = current.getWind() != null ? current.getWind().getSpeed() : 0.0;
        double windKmh = WeatherUtils.msToKmh(windMs);
        double windMph = WeatherUtils.kmhToMph(windKmh);
        int windDeg = current.getWind() != null ? current.getWind().getDeg() : 0;
        String windDirText = WeatherUtils.degreesToCompassDirection(windDeg);

        double visibilityKm = current.getVisibility() / 1000.0;
        int cloudiness = current.getClouds() != null ? current.getClouds().getAll() : 0;

        String weatherMain = "Clear";
        String weatherDesc = "clear sky";
        String iconCode = "01d";
        if (current.getWeather() != null && !current.getWeather().isEmpty()) {
            OpenWeatherCurrentResponse.Weather w = current.getWeather().get(0);
            weatherMain = w.getMain();
            weatherDesc = w.getDescription();
            iconCode = w.getIcon();
        }

        String backgroundTheme = WeatherUtils.getBackgroundTheme(weatherMain, iconCode);
        String fontAwesomeIcon = WeatherUtils.getFontAwesomeIcon(weatherMain, iconCode);

        long dt = current.getDt();
        int timezone = current.getTimezone();
        long sunrise = current.getSys() != null ? current.getSys().getSunrise() : 0;
        long sunset = current.getSys() != null ? current.getSys().getSunset() : 0;
        int daylightProgress = DateUtils.calculateDaylightProgress(sunrise, sunset, dt);

        double uvIndex = calculateEstimatedUvIndex(cloudiness, iconCode.endsWith("d"));

        AirQualityDto airQuality;
        if (pollution != null && pollution.getList() != null && !pollution.getList().isEmpty()) {
            OpenWeatherAirPollutionResponse.PollutionItem item = pollution.getList().get(0);
            airQuality = WeatherUtils.buildAirQualityDto(
                    item.getMain().getAqi(),
                    item.getComponents().getPm25(),
                    item.getComponents().getPm10(),
                    item.getComponents().getO3(),
                    item.getComponents().getNo2()
            );
        } else {
            airQuality = WeatherUtils.buildAirQualityDto(1, 10.0, 18.0, 40.0, 15.0);
        }

        List<HourlyForecastDto> hourlyForecast = transformHourlyForecast(forecast, timezone);
        List<ForecastDayDto> dailyForecast = transformDailyForecast(forecast, timezone, tempC);

        return WeatherResponseDto.builder()
                .cityName(cityName)
                .countryName(countryCode)
                .countryCode(countryCode)
                .latitude(lat)
                .longitude(lon)
                .tempC(tempC)
                .tempF(tempF)
                .feelsLikeC(feelsLikeC)
                .feelsLikeF(feelsLikeF)
                .minTempC(minTempC)
                .maxTempC(maxTempC)
                .minTempF(minTempF)
                .maxTempF(maxTempF)
                .humidity(humidity)
                .pressure(pressure)
                .windSpeedKmh(windKmh)
                .windSpeedMph(windMph)
                .windDegree(windDeg)
                .windDirectionText(windDirText)
                .visibilityKm(visibilityKm)
                .cloudinessPercent(cloudiness)
                .weatherMain(weatherMain)
                .weatherDescription(weatherDesc)
                .iconCode(iconCode)
                .fontAwesomeIcon(fontAwesomeIcon)
                .backgroundTheme(backgroundTheme)
                .lastUpdatedTime(DateUtils.formatTime(dt, timezone))
                .currentDate(DateUtils.formatDate(dt, timezone))
                .sunriseTime(DateUtils.formatTime(sunrise, timezone))
                .sunsetTime(DateUtils.formatTime(sunset, timezone))
                .daylightProgressPercent(daylightProgress)
                .isDaytime(!iconCode.endsWith("n"))
                .uvIndex(uvIndex)
                .uvCategory(WeatherUtils.getUvCategory(uvIndex))
                .airQuality(airQuality)
                .recommendation(WeatherUtils.generateRecommendation(weatherMain, tempC, uvIndex))
                .hourlyForecast(hourlyForecast)
                .dailyForecast(dailyForecast)
                .alerts(Collections.emptyList())
                .isDemoData(false)
                .activeUnit(activeUnit)
                .build();
    }

    private List<HourlyForecastDto> transformHourlyForecast(OpenWeatherForecastResponse forecast, int timezone) {
        List<HourlyForecastDto> list = new ArrayList<>();
        if (forecast == null || forecast.getList() == null) return list;

        forecast.getList().stream().limit(8).forEach(item -> {
            int tC = (int) Math.round(item.getMain().getTemp());
            int feelsC = (int) Math.round(item.getMain().getFeelsLike());
            String main = item.getWeather() != null && !item.getWeather().isEmpty() ? item.getWeather().get(0).getMain() : "Clear";
            String desc = item.getWeather() != null && !item.getWeather().isEmpty() ? item.getWeather().get(0).getDescription() : "clear";
            String icon = item.getWeather() != null && !item.getWeather().isEmpty() ? item.getWeather().get(0).getIcon() : "01d";
            int pop = (int) Math.round(item.getPop() * 100.0);
            double windKmh = WeatherUtils.msToKmh(item.getWind() != null ? item.getWind().getSpeed() : 0.0);

            list.add(HourlyForecastDto.builder()
                    .time(DateUtils.formatTime(item.getDt(), timezone))
                    .tempC(tC)
                    .tempF(WeatherUtils.celsiusToFahrenheit(tC))
                    .feelsLikeC(feelsC)
                    .feelsLikeF(WeatherUtils.celsiusToFahrenheit(feelsC))
                    .weatherMain(main)
                    .weatherDescription(desc)
                    .iconCode(icon)
                    .fontAwesomeIcon(WeatherUtils.getFontAwesomeIcon(main, icon))
                    .popPercent(pop)
                    .windSpeedKmh(windKmh)
                    .windSpeedMph(WeatherUtils.kmhToMph(windKmh))
                    .build());
        });
        return list;
    }

    private List<ForecastDayDto> transformDailyForecast(OpenWeatherForecastResponse forecast, int timezone, int baseTemp) {
        List<ForecastDayDto> days = new ArrayList<>();
        if (forecast == null || forecast.getList() == null) return days;

        // Group 3-hour entries by Date
        Map<String, List<OpenWeatherForecastResponse.ForecastItem>> grouped = new LinkedHashMap<>();
        for (OpenWeatherForecastResponse.ForecastItem item : forecast.getList()) {
            String dateKey = DateUtils.formatShortDate(item.getDt(), timezone);
            grouped.computeIfAbsent(dateKey, k -> new ArrayList<>()).add(item);
        }

        int dayIndex = 0;
        for (Map.Entry<String, List<OpenWeatherForecastResponse.ForecastItem>> entry : grouped.entrySet()) {
            if (dayIndex >= 5) break;

            List<OpenWeatherForecastResponse.ForecastItem> dayItems = entry.getValue();
            double minTemp = dayItems.stream().mapToDouble(i -> i.getMain().getTempMin()).min().orElse(baseTemp - 3);
            double maxTemp = dayItems.stream().mapToDouble(i -> i.getMain().getTempMax()).max().orElse(baseTemp + 4);
            int avgHumidity = (int) Math.round(dayItems.stream().mapToInt(i -> i.getMain().getHumidity()).average().orElse(60));
            double maxWindMs = dayItems.stream().mapToDouble(i -> i.getWind() != null ? i.getWind().getSpeed() : 0.0).max().orElse(3.0);

            OpenWeatherForecastResponse.ForecastItem midItem = dayItems.get(dayItems.size() / 2);
            String main = midItem.getWeather() != null && !midItem.getWeather().isEmpty() ? midItem.getWeather().get(0).getMain() : "Clear";
            String desc = midItem.getWeather() != null && !midItem.getWeather().isEmpty() ? midItem.getWeather().get(0).getDescription() : "clear";
            String icon = midItem.getWeather() != null && !midItem.getWeather().isEmpty() ? midItem.getWeather().get(0).getIcon() : "01d";
            int maxPop = (int) Math.round(dayItems.stream().mapToDouble(OpenWeatherForecastResponse.ForecastItem::getPop).max().orElse(0.1) * 100.0);

            int minC = (int) Math.round(minTemp);
            int maxC = (int) Math.round(maxTemp);
            double windKmh = WeatherUtils.msToKmh(maxWindMs);

            days.add(ForecastDayDto.builder()
                    .date(entry.getKey())
                    .dayOfWeek(dayIndex == 0 ? "Today" : DateUtils.formatDayOfWeek(midItem.getDt(), timezone))
                    .shortDate(entry.getKey())
                    .minTempC(minC)
                    .maxTempC(maxC)
                    .minTempF(WeatherUtils.celsiusToFahrenheit(minC))
                    .maxTempF(WeatherUtils.celsiusToFahrenheit(maxC))
                    .humidity(avgHumidity)
                    .windSpeedKmh(windKmh)
                    .windSpeedMph(WeatherUtils.kmhToMph(windKmh))
                    .weatherMain(main)
                    .weatherDescription(desc)
                    .iconCode(icon)
                    .fontAwesomeIcon(WeatherUtils.getFontAwesomeIcon(main, icon))
                    .popPercent(maxPop)
                    .conditionClass(WeatherUtils.getBackgroundTheme(main, icon))
                    .build());

            dayIndex++;
        }

        return days;
    }

    private double calculateEstimatedUvIndex(int cloudiness, boolean isDaytime) {
        if (!isDaytime) return 0.0;
        double baseUv = 7.5;
        double cloudFactor = (100 - cloudiness) / 100.0;
        return Math.round((baseUv * cloudFactor + 1.0) * 10.0) / 10.0;
    }
}
