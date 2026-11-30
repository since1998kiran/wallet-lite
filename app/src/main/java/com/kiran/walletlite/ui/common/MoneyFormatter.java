package com.kiran.walletlite.ui.common;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;
import java.util.Map;

public final class MoneyFormatter {
    private static final Locale FORMAT_LOCALE = Locale.US;
    private static final Map<String, String> SYMBOL_OVERRIDES = Map.of(
            "SGD", "S$"
    );

    private MoneyFormatter() {}

    public static String format(BigDecimal amount, Currency currency) {
        if (amount == null || currency == null) {
            return "";
        }
        NumberFormat baseFormatter = NumberFormat.getCurrencyInstance(FORMAT_LOCALE);
        baseFormatter.setCurrency(currency);
        baseFormatter.setMinimumFractionDigits(2);
        baseFormatter.setMaximumFractionDigits(2);

        String override = SYMBOL_OVERRIDES.get(currency.getCurrencyCode());
        if (override != null) {
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(FORMAT_LOCALE);
            symbols.setCurrencySymbol(override);
            ((DecimalFormat) baseFormatter).setDecimalFormatSymbols(symbols);
        }
        return baseFormatter.format(amount);
    }

    public static String formatSigned(BigDecimal signedAmount, Currency currency) {
        if (signedAmount == null || currency == null) {
            return "";
        }
        String formatted = format(signedAmount.abs(), currency);
        if (signedAmount.signum() < 0) {
            return "-" + formatted;
        }
        return "+" + formatted;
    }
}