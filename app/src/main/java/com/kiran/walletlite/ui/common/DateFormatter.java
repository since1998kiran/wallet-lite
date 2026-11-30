package com.kiran.walletlite.ui.common;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class DateFormatter {
    private static final Locale FORMAT_LOCALE = Locale.US;
    private static final String DATE_PATTERN = "dd MMM yyyy";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN, FORMAT_LOCALE);

    private DateFormatter() {}

    public static String format(Instant instant, ZoneId zone) {
        if (instant == null) {
            return "";
        }
        return FORMATTER.withZone(zone).format(instant);
    }

    public static String format(Instant instant) {
        return format(instant, ZoneId.systemDefault());
    }
}