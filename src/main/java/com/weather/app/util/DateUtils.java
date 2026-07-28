package com.weather.app.util;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utility functions for date, time, and timezone conversions.
 */
public class DateUtils {

    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("EEEE, MMM dd, yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DAY_FORMATTER = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_DATE_FORMATTER = DateTimeFormatter.ofPattern("MMM dd", Locale.ENGLISH);

    /**
     * Format unix timestamp (in seconds) to time string e.g. "08:30 AM".
     */
    public static String formatTime(long epochSeconds, int timezoneOffsetSeconds) {
        if (epochSeconds <= 0) return "N/A";
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, zoneOffset);
        return ldt.format(TIME_FORMATTER);
    }

    /**
     * Format current date string e.g. "Monday, Jul 27, 2026".
     */
    public static String formatDate(long epochSeconds, int timezoneOffsetSeconds) {
        if (epochSeconds <= 0) epochSeconds = System.currentTimeMillis() / 1000;
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, zoneOffset);
        return ldt.format(DATE_FORMATTER);
    }

    /**
     * Format day of week e.g. "Tuesday".
     */
    public static String formatDayOfWeek(long epochSeconds, int timezoneOffsetSeconds) {
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, zoneOffset);
        return ldt.format(DAY_FORMATTER);
    }

    /**
     * Format short date e.g. "Jul 28".
     */
    public static String formatShortDate(long epochSeconds, int timezoneOffsetSeconds) {
        Instant instant = Instant.ofEpochSecond(epochSeconds);
        ZoneOffset zoneOffset = ZoneOffset.ofTotalSeconds(timezoneOffsetSeconds);
        LocalDateTime ldt = LocalDateTime.ofInstant(instant, zoneOffset);
        return ldt.format(SHORT_DATE_FORMATTER);
    }

    /**
     * Calculate daylight arc progress percentage (0 to 100).
     */
    public static int calculateDaylightProgress(long sunriseEpoch, long sunsetEpoch, long currentEpoch) {
        if (sunriseEpoch <= 0 || sunsetEpoch <= 0 || sunsetEpoch <= sunriseEpoch) {
            return 50; // Fallback
        }
        if (currentEpoch <= sunriseEpoch) return 0;
        if (currentEpoch >= sunsetEpoch) return 100;
        double progress = (double) (currentEpoch - sunriseEpoch) / (sunsetEpoch - sunriseEpoch);
        return (int) Math.round(progress * 100.0);
    }
}
