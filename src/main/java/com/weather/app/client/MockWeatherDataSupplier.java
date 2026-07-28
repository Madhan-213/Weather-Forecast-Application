package com.weather.app.client;

import com.weather.app.dto.*;
import com.weather.app.util.DateUtils;
import com.weather.app.util.WeatherUtils;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Interactive Demo Data Supplier producing realistic weather forecasts for major global cities.
 * Serves as a resilient fallback when an OpenWeatherMap API key is not configured.
 */
@Component
public class MockWeatherDataSupplier {

    public WeatherResponseDto getMockWeatherForCity(String cityName, String unit) {
        String normalized = cityName != null ? cityName.trim().toLowerCase(Locale.ROOT) : "bangalore";

        // City Specific Data presets
        double lat;
        double lon;
        String countryName;
        String countryCode;
        int baseTempC;
        String weatherMain;
        String weatherDescription;
        String iconCode;
        int humidity;
        int pressure;
        double windSpeedKmh;
        int windDegree;
        double visibilityKm;
        int cloudiness;
        double uvIndex;

        if (normalized.contains("london")) {
            lat = 51.5074; lon = -0.1278;
            countryName = "United Kingdom"; countryCode = "GB";
            baseTempC = 19; weatherMain = "Rain"; weatherDescription = "moderate rain showers";
            iconCode = "10d"; humidity = 78; pressure = 1012; windSpeedKmh = 14.5;
            windDegree = 210; visibilityKm = 9.0; cloudiness = 75; uvIndex = 4.2;
        } else if (normalized.contains("tokyo")) {
            lat = 35.6762; lon = 139.6503;
            countryName = "Japan"; countryCode = "JP";
            baseTempC = 26; weatherMain = "Clear"; weatherDescription = "clear sky";
            iconCode = "01d"; humidity = 55; pressure = 1018; windSpeedKmh = 9.2;
            windDegree = 90; visibilityKm = 10.0; cloudiness = 10; uvIndex = 7.5;
        } else if (normalized.contains("new york")) {
            lat = 40.7128; lon = -74.0060;
            countryName = "United States"; countryCode = "US";
            baseTempC = 24; weatherMain = "Clouds"; weatherDescription = "scattered clouds";
            iconCode = "03d"; humidity = 62; pressure = 1015; windSpeedKmh = 18.0;
            windDegree = 280; visibilityKm = 10.0; cloudiness = 40; uvIndex = 6.0;
        } else if (normalized.contains("sydney")) {
            lat = -33.8688; lon = 151.2093;
            countryName = "Australia"; countryCode = "AU";
            baseTempC = 16; weatherMain = "Clear"; weatherDescription = "clear night sky";
            iconCode = "01n"; humidity = 68; pressure = 1022; windSpeedKmh = 11.0;
            windDegree = 160; visibilityKm = 10.0; cloudiness = 5; uvIndex = 1.0;
        } else if (normalized.contains("paris")) {
            lat = 48.8566; lon = 2.3522;
            countryName = "France"; countryCode = "FR";
            baseTempC = 22; weatherMain = "Clouds"; weatherDescription = "broken clouds";
            iconCode = "04d"; humidity = 60; pressure = 1014; windSpeedKmh = 12.0;
            windDegree = 240; visibilityKm = 10.0; cloudiness = 65; uvIndex = 5.0;
        } else { // Default / Bangalore / Fallback city generator
            lat = 12.9716; lon = 77.5946;
            countryName = "India"; countryCode = "IN";
            baseTempC = 28; weatherMain = "Clouds"; weatherDescription = "scattered clouds with mild breeze";
            iconCode = "02d"; humidity = 65; pressure = 1013; windSpeedKmh = 13.0;
            windDegree = 190; visibilityKm = 10.0; cloudiness = 30; uvIndex = 8.1;
        }

        // Format City Name cleanly (Capitalized)
        String displayName = capitalizeCity(cityName);

        long nowEpoch = Instant.now().getEpochSecond();
        int timezoneOffset = (int) Math.round(lon * 240); // Approximate timezone calculation

        // Solar math
        long sunriseEpoch = nowEpoch - 14400; // 4 hours ago
        long sunsetEpoch = nowEpoch + 28800;  // 8 hours from now
        int daylightProgress = DateUtils.calculateDaylightProgress(sunriseEpoch, sunsetEpoch, nowEpoch);

        // Current temps
        int feelsLikeC = baseTempC + 1;
        int minTempC = baseTempC - 4;
        int maxTempC = baseTempC + 4;

        // F Conversions
        int tempF = WeatherUtils.celsiusToFahrenheit(baseTempC);
        int feelsLikeF = WeatherUtils.celsiusToFahrenheit(feelsLikeC);
        int minTempF = WeatherUtils.celsiusToFahrenheit(minTempC);
        int maxTempF = WeatherUtils.celsiusToFahrenheit(maxTempC);

        // Wind
        double windSpeedMph = WeatherUtils.kmhToMph(windSpeedKmh);
        String windDirText = WeatherUtils.degreesToCompassDirection(windDegree);

        // Icons & Background
        String backgroundTheme = WeatherUtils.getBackgroundTheme(weatherMain, iconCode);
        String fontAwesomeIcon = WeatherUtils.getFontAwesomeIcon(weatherMain, iconCode);

        // Air Quality
        AirQualityDto airQuality = WeatherUtils.buildAirQualityDto(2, 12.4, 25.1, 45.0, 18.2);

        // Forecasts
        List<HourlyForecastDto> hourlyForecast = generateHourlyForecast(baseTempC, weatherMain, iconCode);
        List<ForecastDayDto> dailyForecast = generateDailyForecast(baseTempC, weatherMain, iconCode, timezoneOffset);

        // Alerts
        List<WeatherAlertDto> alerts = new ArrayList<>();
        if (weatherMain.equalsIgnoreCase("Thunderstorm")) {
            alerts.add(WeatherAlertDto.builder()
                    .title("Severe Thunderstorm Warning")
                    .severity("warning")
                    .description("Strong winds and lightning observed near the metropolitan area. Stay indoors.")
                    .effectiveTime("Valid until 11:00 PM")
                    .build());
        }

        return WeatherResponseDto.builder()
                .cityName(displayName)
                .countryName(countryName)
                .countryCode(countryCode)
                .latitude(lat)
                .longitude(lon)
                .tempC(baseTempC)
                .tempF(tempF)
                .feelsLikeC(feelsLikeC)
                .feelsLikeF(feelsLikeF)
                .minTempC(minTempC)
                .maxTempC(maxTempC)
                .minTempF(minTempF)
                .maxTempF(maxTempF)
                .humidity(humidity)
                .pressure(pressure)
                .windSpeedKmh(windSpeedKmh)
                .windSpeedMph(windSpeedMph)
                .windDegree(windDegree)
                .windDirectionText(windDirText)
                .visibilityKm(visibilityKm)
                .cloudinessPercent(cloudiness)
                .weatherMain(weatherMain)
                .weatherDescription(weatherDescription)
                .iconCode(iconCode)
                .fontAwesomeIcon(fontAwesomeIcon)
                .backgroundTheme(backgroundTheme)
                .lastUpdatedTime(DateUtils.formatTime(nowEpoch, timezoneOffset))
                .currentDate(DateUtils.formatDate(nowEpoch, timezoneOffset))
                .sunriseTime(DateUtils.formatTime(sunriseEpoch, timezoneOffset))
                .sunsetTime(DateUtils.formatTime(sunsetEpoch, timezoneOffset))
                .daylightProgressPercent(daylightProgress)
                .isDaytime(!iconCode.endsWith("n"))
                .uvIndex(uvIndex)
                .uvCategory(WeatherUtils.getUvCategory(uvIndex))
                .airQuality(airQuality)
                .recommendation(WeatherUtils.generateRecommendation(weatherMain, baseTempC, uvIndex))
                .hourlyForecast(hourlyForecast)
                .dailyForecast(dailyForecast)
                .alerts(alerts)
                .isDemoData(true)
                .activeUnit(unit != null ? unit.toUpperCase() : "C")
                .build();
    }

    public List<CitySuggestionDto> getMockSuggestions(String query) {
        List<CitySuggestionDto> suggestions = new ArrayList<>();
        if (query == null || query.isBlank()) return suggestions;

        String q = query.trim().toLowerCase(Locale.ROOT);
        List<CitySuggestionDto> pool = List.of(
                new CitySuggestionDto("London", "United Kingdom", "England", 51.5074, -0.1278, "London, GB"),
                new CitySuggestionDto("Bangalore", "India", "Karnataka", 12.9716, 77.5946, "Bangalore, IN"),
                new CitySuggestionDto("Tokyo", "Japan", "Tokyo", 35.6762, 139.6503, "Tokyo, JP"),
                new CitySuggestionDto("New York", "United States", "New York", 40.7128, -74.0060, "New York, US"),
                new CitySuggestionDto("Sydney", "Australia", "New South Wales", -33.8688, 151.2093, "Sydney, AU"),
                new CitySuggestionDto("Paris", "France", "Île-de-France", 48.8566, 2.3522, "Paris, FR"),
                new CitySuggestionDto("Berlin", "Germany", "Berlin", 52.5200, 13.4050, "Berlin, DE"),
                new CitySuggestionDto("Mumbai", "India", "Maharashtra", 19.0760, 72.8777, "Mumbai, IN"),
                new CitySuggestionDto("Toronto", "Canada", "Ontario", 43.6532, -79.3832, "Toronto, CA"),
                new CitySuggestionDto("Singapore", "Singapore", "Singapore", 1.3521, 103.8198, "Singapore, SG")
        );

        for (CitySuggestionDto c : pool) {
            if (c.getName().toLowerCase().startsWith(q) || c.getDisplayName().toLowerCase().contains(q)) {
                suggestions.add(c);
            }
        }
        return suggestions;
    }

    private List<HourlyForecastDto> generateHourlyForecast(int baseTemp, String weatherMain, String iconCode) {
        List<HourlyForecastDto> hourly = new ArrayList<>();
        String[] times = {"Now", "12 PM", "03 PM", "06 PM", "09 PM", "12 AM", "03 AM", "06 AM"};
        int[] tempOffsets = {0, 2, 3, 1, -1, -3, -4, -2};

        for (int i = 0; i < times.length; i++) {
            int tC = baseTemp + tempOffsets[i];
            hourly.add(HourlyForecastDto.builder()
                    .time(times[i])
                    .tempC(tC)
                    .tempF(WeatherUtils.celsiusToFahrenheit(tC))
                    .feelsLikeC(tC + 1)
                    .feelsLikeF(WeatherUtils.celsiusToFahrenheit(tC + 1))
                    .weatherMain(weatherMain)
                    .weatherDescription(weatherMain.toLowerCase())
                    .iconCode(iconCode)
                    .fontAwesomeIcon(WeatherUtils.getFontAwesomeIcon(weatherMain, iconCode))
                    .popPercent(weatherMain.equalsIgnoreCase("Rain") ? 80 : 15)
                    .windSpeedKmh(12.0)
                    .windSpeedMph(7.5)
                    .build());
        }
        return hourly;
    }

    private List<ForecastDayDto> generateDailyForecast(int baseTemp, String weatherMain, String iconCode, int timezoneOffset) {
        List<ForecastDayDto> daily = new ArrayList<>();
        long nowEpoch = Instant.now().getEpochSecond();
        long daySeconds = 86400;

        String[] days = {"Today", "Tue", "Wed", "Thu", "Fri"};
        int[] minOffsets = {-3, -4, -2, -3, -5};
        int[] maxOffsets = {4, 5, 3, 4, 2};

        for (int i = 0; i < 5; i++) {
            long targetEpoch = nowEpoch + (i * daySeconds);
            int minC = baseTemp + minOffsets[i];
            int maxC = baseTemp + maxOffsets[i];

            daily.add(ForecastDayDto.builder()
                    .date(DateUtils.formatShortDate(targetEpoch, timezoneOffset))
                    .dayOfWeek(i == 0 ? "Today" : DateUtils.formatDayOfWeek(targetEpoch, timezoneOffset))
                    .shortDate(DateUtils.formatShortDate(targetEpoch, timezoneOffset))
                    .minTempC(minC)
                    .maxTempC(maxC)
                    .minTempF(WeatherUtils.celsiusToFahrenheit(minC))
                    .maxTempF(WeatherUtils.celsiusToFahrenheit(maxC))
                    .humidity(60 + (i * 2))
                    .windSpeedKmh(14.0 - i)
                    .windSpeedMph(8.5)
                    .weatherMain(i % 2 == 0 ? weatherMain : "Clear")
                    .weatherDescription(i % 2 == 0 ? weatherMain.toLowerCase() : "clear sky")
                    .iconCode(i % 2 == 0 ? iconCode : "01d")
                    .fontAwesomeIcon(WeatherUtils.getFontAwesomeIcon(i % 2 == 0 ? weatherMain : "Clear", i % 2 == 0 ? iconCode : "01d"))
                    .popPercent(i % 2 == 0 ? 40 : 10)
                    .conditionClass(WeatherUtils.getBackgroundTheme(i % 2 == 0 ? weatherMain : "Clear", iconCode))
                    .build());
        }
        return daily;
    }

    private String capitalizeCity(String city) {
        if (city == null || city.isBlank()) return "Bangalore";
        String[] words = city.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.isEmpty()) {
                sb.append(Character.toUpperCase(w.charAt(0)))
                  .append(w.substring(1).toLowerCase())
                  .append(" ");
            }
        }
        return sb.toString().trim();
    }
}
