package com.example.timeapi;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class IncidentParserTest {
    @Test
    void parsesIncidentAndCalculatesDuration() {
        Incident incident = IncidentParser.parse("INC-1;billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z");

        assertEquals("INC-1", incident.id());
        assertEquals("billing", incident.service());
        assertEquals(Duration.ofMinutes(150), incident.duration());
    }

    @Test
    void rejectsInvalidTimestampBlankIdAndReversedTimes() {
        assertThrows(IllegalArgumentException.class,
                () -> IncidentParser.parse("INC-1;billing;2024-03-30 22:30;2024-03-31T01:00:00Z"));
        assertThrows(IllegalArgumentException.class,
                () -> IncidentParser.parse(";billing;2024-03-30T22:30:00Z;2024-03-31T01:00:00Z"));
        assertThrows(IllegalArgumentException.class,
                () -> IncidentParser.parse("INC-1;billing;2024-03-31T01:00:00Z;2024-03-30T22:30:00Z"));
    }

    @Test
    void incidentRejectsBlankServiceAndNullTimestamps() {
        assertThrows(IllegalArgumentException.class, () -> new Incident(
                "INC-1", " ", Instant.EPOCH, Instant.EPOCH));
        assertThrows(NullPointerException.class, () -> new Incident(
                "INC-1", "billing", null, Instant.EPOCH));
    }
}
