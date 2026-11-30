package com.kiran.walletlite.ui.common;

import org.junit.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.Assert.*;

public class DateFormatterTest {
    @Test
    public void format_utc_returnsExpectedFormat() {
        // 2026-08-01T12:00:00Z
        Instant instant = Instant.parse("2026-08-01T12:00:00Z");
        String result = DateFormatter.format(instant, ZoneOffset.UTC);
        assertEquals("01 Aug 2026", result);
    }

    @Test
    public void format_zoneOffsetHonored() {
        // 2026-08-01T20:00:00Z -> 2026-08-02T01:45:00+05:45 (using ZoneOffset)
        Instant instant = Instant.parse("2026-08-01T20:00:00Z");
        java.time.ZoneOffset zone = java.time.ZoneOffset.ofHoursMinutes(5, 45);
        String result = DateFormatter.format(instant, zone);
        assertEquals("02 Aug 2026", result);
    }

    @Test
    public void format_null_returnsEmpty() {
        String result = DateFormatter.format(null, ZoneOffset.UTC);
        assertEquals("", result);
    }
}