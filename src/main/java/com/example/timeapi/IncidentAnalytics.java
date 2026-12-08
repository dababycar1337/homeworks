package com.example.timeapi;

import java.math.BigInteger;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.TreeMap;

public final class IncidentAnalytics {
    private static final BigInteger NANOS_PER_SECOND = BigInteger.valueOf(1_000_000_000L);
    private static final Comparator<Incident> INCIDENT_ORDER =
            Comparator.comparing(Incident::startedAt).thenComparing(Incident::id);

    private IncidentAnalytics() {
    }

    public static Duration totalDowntime(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        Duration total = Duration.ZERO;
        for (Incident incident : incidents) {
            total = total.plus(requireIncident(incident).duration());
        }
        return total;
    }

    public static Duration averageDowntime(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        if (incidents.isEmpty()) {
            return Duration.ZERO;
        }

        BigInteger totalNanos = BigInteger.ZERO;
        for (Incident incident : incidents) {
            Duration duration = requireIncident(incident).duration();
            BigInteger seconds = BigInteger.valueOf(duration.getSeconds());
            totalNanos = totalNanos.add(seconds.multiply(NANOS_PER_SECOND))
                    .add(BigInteger.valueOf(duration.getNano()));
        }

        BigInteger averageNanos = totalNanos.divide(BigInteger.valueOf(incidents.size()));
        BigInteger[] secondsAndNanos = averageNanos.divideAndRemainder(NANOS_PER_SECOND);
        return Duration.ofSeconds(secondsAndNanos[0].longValueExact(), secondsAndNanos[1].longValueExact());
    }

    public static Optional<Incident> longestIncident(List<Incident> incidents) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        return incidents.stream()
                .map(IncidentAnalytics::requireIncident)
                .min(Comparator.comparing(Incident::duration).reversed()
                        .thenComparing(Incident::startedAt)
                        .thenComparing(Incident::id));
    }

    public static Map<LocalDate, List<Incident>> groupByStartDate(List<Incident> incidents, ZoneId zone) {
        Objects.requireNonNull(incidents, "incidents must not be null");
        Objects.requireNonNull(zone, "zone must not be null");
        Map<LocalDate, List<Incident>> grouped = new TreeMap<>();
        for (Incident incident : incidents) {
            Incident validIncident = requireIncident(incident);
            LocalDate date = validIncident.startedAt().atZone(zone).toLocalDate();
            grouped.computeIfAbsent(date, ignored -> new ArrayList<>()).add(validIncident);
        }
        grouped.values().forEach(group -> group.sort(INCIDENT_ORDER));
        return grouped;
    }

    private static Incident requireIncident(Incident incident) {
        return Objects.requireNonNull(incident, "incidents must not contain null");
    }
}
