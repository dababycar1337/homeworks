package com.example.timeapi;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class MaintenanceScheduler {
    private final Clock clock;

    public MaintenanceScheduler(Clock clock) {
        this.clock = Objects.requireNonNull(clock, "clock must not be null");
    }

    public MaintenanceWindow nextWindow(
            LocalDate date,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(localStart, "localStart must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        Objects.requireNonNull(zone, "zone must not be null");
        Objects.requireNonNull(policy, "policy must not be null");
        if (duration.isZero() || duration.isNegative()) {
            throw new IllegalArgumentException("duration must be positive");
        }

        LocalDateTime localDateTime = LocalDateTime.of(date, localStart);
        List<java.time.ZoneOffset> offsets = zone.getRules().getValidOffsets(localDateTime);
        if (offsets.isEmpty()) {
            throw new DateTimeException("Local start time does not exist in zone " + zone + ": " + localDateTime);
        }

        ZonedDateTime zonedStart = ZonedDateTime.ofLocal(localDateTime, zone, null);
        if (offsets.size() > 1) {
            zonedStart = policy == OverlapPolicy.EARLIER
                    ? zonedStart.withEarlierOffsetAtOverlap()
                    : zonedStart.withLaterOffsetAtOverlap();
        }

        Instant start = zonedStart.toInstant();
        Instant end = start.plus(duration);
        if (end.isBefore(start)) {
            throw new DateTimeException("Window end must not be before start");
        }
        return new MaintenanceWindow(start, end);
    }

    public List<MaintenanceWindow> upcomingWindows(
            int days,
            LocalTime localStart,
            Duration duration,
            ZoneId zone,
            OverlapPolicy policy) {
        if (days < 0) {
            throw new IllegalArgumentException("days must not be negative");
        }
        Objects.requireNonNull(localStart, "localStart must not be null");
        Objects.requireNonNull(duration, "duration must not be null");
        Objects.requireNonNull(zone, "zone must not be null");
        Objects.requireNonNull(policy, "policy must not be null");
        LocalDate firstDate = LocalDate.now(clock.withZone(zone));
        List<MaintenanceWindow> windows = new ArrayList<>(days);
        for (int day = 0; day < days; day++) {
            windows.add(nextWindow(firstDate.plusDays(day), localStart, duration, zone, policy));
        }
        return List.copyOf(windows);
    }
}
