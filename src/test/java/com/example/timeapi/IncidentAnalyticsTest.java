package com.example.timeapi;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class IncidentAnalyticsTest {
    @Test
    void calculatesTotalsAverageAndLongestIncident() {
        Incident first = incident("B", "2024-03-30T23:30:00Z", "2024-03-30T23:30:00.000000001Z");
        Incident second = incident("A", "2024-03-30T23:30:00Z", "2024-03-30T23:30:00.000000004Z");
        Incident third = incident("C", "2024-03-30T23:31:00Z", "2024-03-30T23:31:00.000000002Z");
        List<Incident> incidents = List.of(first, second, third);

        assertEquals(Duration.ofNanos(7), IncidentAnalytics.totalDowntime(incidents));
        assertEquals(Duration.ofNanos(2), IncidentAnalytics.averageDowntime(incidents));
        assertEquals(second, IncidentAnalytics.longestIncident(incidents).orElseThrow());
    }

    @Test
    void emptyListReturnsZeroAndNoLongestIncident() {
        assertEquals(Duration.ZERO, IncidentAnalytics.totalDowntime(List.of()));
        assertEquals(Duration.ZERO, IncidentAnalytics.averageDowntime(List.of()));
        assertFalse(IncidentAnalytics.longestIncident(List.of()).isPresent());
    }

    @Test
    void averageUsesNanosecondsWithoutLongOverflow() {
        Instant end = Instant.ofEpochSecond(6_000_000_000L);
        List<Incident> incidents = List.of(
                new Incident("A", "service", Instant.EPOCH, end),
                new Incident("B", "service", Instant.EPOCH, end));

        assertEquals(Duration.ofSeconds(6_000_000_000L), IncidentAnalytics.averageDowntime(incidents));
    }

    @Test
    void longestTieBreaksByEarlierStartThenId() {
        Incident laterStart = incident("A", "2024-03-30T00:00:01Z", "2024-03-30T00:00:03Z");
        Incident largerId = incident("B", "2024-03-30T00:00:00Z", "2024-03-30T00:00:02Z");
        Incident smallerId = incident("A", "2024-03-30T00:00:00Z", "2024-03-30T00:00:02Z");

        assertEquals(smallerId, IncidentAnalytics.longestIncident(
                List.of(laterStart, largerId, smallerId)).orElseThrow());
    }

    @Test
    void groupsByLocalStartDateAndSortsGroupsAndMembers() {
        Incident utcDateNext = incident("B", "2024-03-30T23:30:00Z", "2024-03-30T23:31:00Z");
        Incident utcDateSame = incident("A", "2024-03-30T22:30:00Z", "2024-03-30T22:31:00Z");

        Map<LocalDate, List<Incident>> grouped = IncidentAnalytics.groupByStartDate(
                List.of(utcDateNext, utcDateSame), ZoneId.of("Europe/Berlin"));

        assertEquals(List.of(LocalDate.of(2024, 3, 30), LocalDate.of(2024, 3, 31)),
                List.copyOf(grouped.keySet()));
        assertEquals(List.of(utcDateSame), grouped.get(LocalDate.of(2024, 3, 30)));
        assertEquals(List.of(utcDateNext), grouped.get(LocalDate.of(2024, 3, 31)));
    }

    private static Incident incident(String id, String start, String end) {
        return new Incident(id, "service", Instant.parse(start), Instant.parse(end));
    }
}
