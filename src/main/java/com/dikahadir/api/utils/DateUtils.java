package com.dikahadir.api.utils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Date helpers. Tests must never rely on hardcoded calendar dates, because the target
 * environment keeps moving and stale ranges silently return empty datasets.
 */
public final class DateUtils {

    public static final ZoneId JAKARTA = ZoneId.of("Asia/Jakarta");

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATE_TIME_ISO =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");

    private DateUtils() {
    }

    public static LocalDate today() {
        return LocalDate.now(JAKARTA);
    }

    public static String todayIso() {
        return today().format(DATE);
    }

    public static String daysAgoIso(int days) {
        return today().minusDays(days).format(DATE);
    }

    public static String daysAheadIso(int days) {
        return today().plusDays(days).format(DATE);
    }

    public static String firstDayOfMonthIso() {
        return today().withDayOfMonth(1).format(DATE);
    }

    public static String currentMonthNumber() {
        return String.valueOf(today().getMonthValue());
    }

    public static String currentYear() {
        return String.valueOf(today().getYear());
    }

    /**
     * UTC timestamp in the {@code yyyy-MM-dd'T'HH:mm:ss.SSS'Z'} shape used by the API.
     */
    public static String utcTimestamp(int hoursFromNow) {
        LocalDateTime value = LocalDateTime.now(ZoneId.of("UTC")).plusHours(hoursFromNow);
        return value.format(DATE_TIME_ISO);
    }

    public static String utcTimestampAt(int hour, int minute) {
        LocalDateTime value = LocalDate.now(ZoneId.of("UTC")).atTime(hour, minute);
        return value.format(DATE_TIME_ISO);
    }

    public static String futureTimestamp(int daysAhead, int hour, int minute) {
        LocalDateTime value = LocalDate.now(ZoneId.of("UTC")).plusDays(daysAhead).atTime(hour, minute);
        return value.format(DATE_TIME_ISO);
    }

    public static String uniqueSuffix() {
        return System.currentTimeMillis() + "" + ThreadLocalRandom.current().nextInt(100, 999);
    }
}
