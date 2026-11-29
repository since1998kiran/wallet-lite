package com.kiran.walletlite.ui.common;

import android.content.Context;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Currency;
import java.util.Locale;

public final class MoneyFormatter {
    private MoneyFormatter() {}

    public static String format(Context context, BigDecimal amount, Currency currency) {
        if (amount == null || currency == null) {
            return context.getString(com.kiran.walletlite.R.string.amount_unknown);
        }
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.getDefault());
        formatter.setCurrency(currency);
        formatter.setMinimumFractionDigits(currency.getDefaultFractionDigits());
        formatter.setMaximumFractionDigits(currency.getDefaultFractionDigits());
        return formatter.format(amount);
    }

    public static String formatPlain(BigDecimal amount, Currency currency) {
        if (amount == null || currency == null) {
            return "";
        }
        NumberFormat formatter = NumberFormat.getCurrencyInstance(Locale.US);
        formatter.setCurrency(currency);
        formatter.setMinimumFractionDigits(currency.getDefaultFractionDigits());
        formatter.setMaximumFractionDigits(currency.getDefaultFractionDigits());
        return formatter.format(amount);
    }
}