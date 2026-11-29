package com.kiran.walletlite.ui.common;

import android.content.Context;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Locale;

public final class DateFormatter {
    private DateFormatter() {}

    public static String format(Context context, Instant instant) {
        if (instant == null) {
            return context.getString(com.kiran.walletlite.R.string.date_unknown);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
                .withLocale(Locale.getDefault())
                .withZone(ZoneId.systemDefault());
        return formatter.format(instant);
    }

    public static String formatDateOnly(Context context, Instant instant) {
        if (instant == null) {
            return context.getString(com.kiran.walletlite.R.string.date_unknown);
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
                .withLocale(Locale.getDefault())
                .withZone(ZoneId.systemDefault());
        return formatter.format(instant);
    }
}