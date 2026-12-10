package dev.rafex.insightbloom.users.domain.services;

import org.junit.jupiter.api.Test;

import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.*;

class IcsCalendarBuilderTest {

    private static final Pattern UTC_DATE_TIME = Pattern.compile("^\\d{8}T\\d{6}Z$");

    private static String build(String startTime, String endTime, Integer utcOffsetMinutes) {
        return IcsCalendarBuilder.buildIcs(new IcsCalendarBuilder.CalendarEventInput(
                "Charla", "2026-08-01", startTime, endTime, null, utcOffsetMinutes));
    }

    private static String value(String ics, String property) {
        for (String line : ics.split("\r\n")) {
            if (line.startsWith(property + ":")) return line.substring(property.length() + 1);
        }
        return fail("Falta " + property + " en:\n" + ics);
    }

    @Test
    void buildIcs_convertsLocalTimeToUtcWithTheFixedOffset() {
        String ics = build("09:00", null, -360);
        assertEquals("20260801T150000Z", value(ics, "DTSTART"));
    }

    @Test
    void buildIcs_defaultsEndToStartPlusOneHour() {
        String ics = build("09:00", null, -360);
        assertEquals("20260801T160000Z", value(ics, "DTEND"));
    }

    @Test
    void buildIcs_usesTheExplicitEndTime() {
        String ics = build("09:00", "11:30", -360);
        assertEquals("20260801T173000Z", value(ics, "DTEND"));
    }

    @Test
    void buildIcs_treatsMissingOffsetAsUtc() {
        String ics = build("09:00", null, null);
        assertEquals("20260801T090000Z", value(ics, "DTSTART"));
    }

    @Test
    void buildIcs_writesRfc5545UtcDateTimes() {
        String ics = build("09:00", "11:30", -360);
        for (String property : new String[] {"DTSTAMP", "DTSTART", "DTEND"}) {
            assertTrue(UTC_DATE_TIME.matcher(value(ics, property)).matches(),
                    property + " no es una fecha-hora UTC válida: " + value(ics, property));
        }
    }
}
