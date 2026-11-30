package com.kiran.walletlite.ui.common;

import org.junit.Test;

import java.math.BigDecimal;
import java.util.Currency;

import static org.junit.Assert.*;

public class MoneyFormatterTest {
    @Test
    public void format_usd_returnsDollarSymbol() {
        String result = MoneyFormatter.format(new BigDecimal("12450.00"), Currency.getInstance("USD"));
        assertEquals("$12,450.00", result);
    }

    @Test
    public void format_eur_returnsEuroSymbol() {
        String result = MoneyFormatter.format(new BigDecimal("4820.00"), Currency.getInstance("EUR"));
        assertEquals("€4,820.00", result);
    }

    @Test
    public void format_sgd_returnsSSymbol() {
        String result = MoneyFormatter.format(new BigDecimal("8250.00"), Currency.getInstance("SGD"));
        assertEquals("S$8,250.00", result);
    }

    @Test
    public void format_negativeAmount_showsMinusSign() {
        String result = MoneyFormatter.format(new BigDecimal("-120.00"), Currency.getInstance("USD"));
        assertEquals("-$120.00", result);
    }

    @Test
    public void format_zero_returnsZeroWithTwoDecimals() {
        String result = MoneyFormatter.format(BigDecimal.ZERO, Currency.getInstance("USD"));
        assertEquals("$0.00", result);
    }

    @Test
    public void format_roundsToTwoDecimals() {
        String result = MoneyFormatter.format(new BigDecimal("123.456"), Currency.getInstance("USD"));
        assertEquals("$123.46", result);
    }

    @Test
    public void format_nullAmount_returnsEmpty() {
        String result = MoneyFormatter.format(null, Currency.getInstance("USD"));
        assertEquals("", result);
    }

    @Test
    public void format_nullCurrency_returnsEmpty() {
        String result = MoneyFormatter.format(new BigDecimal("100.00"), null);
        assertEquals("", result);
    }

    @Test
    public void formatSigned_positiveUsd_returnsPlusDollar() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("500.00"), Currency.getInstance("USD"));
        assertEquals("+$500.00", result);
    }

    @Test
    public void formatSigned_negativeUsd_returnsMinusDollar() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("-120.00"), Currency.getInstance("USD"));
        assertEquals("-$120.00", result);
    }

    @Test
    public void formatSigned_zero_returnsPlusZero() {
        String result = MoneyFormatter.formatSigned(BigDecimal.ZERO, Currency.getInstance("USD"));
        assertEquals("+$0.00", result);
    }

    @Test
    public void formatSigned_positiveEur_returnsPlusEuro() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("500.00"), Currency.getInstance("EUR"));
        assertEquals("+€500.00", result);
    }

    @Test
    public void formatSigned_negativeEur_returnsMinusEuro() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("-120.00"), Currency.getInstance("EUR"));
        assertEquals("-€120.00", result);
    }

    @Test
    public void formatSigned_positiveSgd_returnsPlusSSymbol() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("500.00"), Currency.getInstance("SGD"));
        assertEquals("+S$500.00", result);
    }

    @Test
    public void formatSigned_negativeSgd_returnsMinusSSymbol() {
        String result = MoneyFormatter.formatSigned(new BigDecimal("-120.00"), Currency.getInstance("SGD"));
        assertEquals("-S$120.00", result);
    }
}