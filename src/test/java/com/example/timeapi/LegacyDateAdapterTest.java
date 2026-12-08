package com.example.timeapi;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.GregorianCalendar;

import static org.junit.jupiter.api.Assertions.assertEquals;

class LegacyDateAdapterTest {
    @Test
    void dateAndInstantRoundTripPreservesMoment() {
        Instant instant = Instant.parse("2024-03-31T01:00:00.123Z");

        assertEquals(instant, LegacyDateAdapter.toInstant(LegacyDateAdapter.toDate(instant)));
        assertEquals(instant, LegacyDateAdapter.toInstant(Date.from(instant)));
    }

    @Test
    void calendarConversionsPreserveMomentAndZone() {
        ZonedDateTime original = Instant.parse("2024-10-27T01:30:00Z")
                .atZone(ZoneId.of("Europe/Berlin"));
        GregorianCalendar calendar = LegacyDateAdapter.toGregorianCalendar(original);
        ZonedDateTime converted = LegacyDateAdapter.toZonedDateTime(calendar);

        assertEquals(original.toInstant(), converted.toInstant());
        assertEquals(original.getZone(), converted.getZone());
        assertEquals(original.toInstant(), LegacyDateAdapter.toGregorianCalendar(converted).toInstant());
    }
}
