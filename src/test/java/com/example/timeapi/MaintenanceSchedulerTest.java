package com.example.timeapi;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MaintenanceSchedulerTest {
    private static final ZoneId BERLIN = ZoneId.of("Europe/Berlin");

    @Test
    void rejectsDaylightSavingGap() {
        MaintenanceScheduler scheduler = scheduler();

        assertThrows(DateTimeException.class, () -> scheduler.nextWindow(
                LocalDate.of(2024, 3, 31), LocalTime.of(2, 30), Duration.ofHours(1),
                BERLIN, OverlapPolicy.EARLIER));
    }

    @Test
    void selectsExplicitOffsetDuringOverlap() {
        MaintenanceScheduler scheduler = scheduler();
        MaintenanceWindow earlier = scheduler.nextWindow(
                LocalDate.of(2024, 10, 27), LocalTime.of(2, 30), Duration.ofHours(1),
                BERLIN, OverlapPolicy.EARLIER);
        MaintenanceWindow later = scheduler.nextWindow(
                LocalDate.of(2024, 10, 27), LocalTime.of(2, 30), Duration.ofHours(1),
                BERLIN, OverlapPolicy.LATER);

        assertEquals(ZoneOffset.ofHours(2), earlier.start().atZone(BERLIN).getOffset());
        assertEquals(ZoneOffset.ofHours(1), later.start().atZone(BERLIN).getOffset());
        assertEquals(Duration.ofHours(1), Duration.between(earlier.start(), later.start()));
    }

    @Test
    void repeatsByCalendarDayAcrossSpringForwardAndUsesFixedClock() {
        MaintenanceScheduler scheduler = scheduler();
        List<MaintenanceWindow> firstCall = scheduler.upcomingWindows(
                2, LocalTime.of(3, 30), Duration.ofMinutes(30), BERLIN, OverlapPolicy.EARLIER);
        List<MaintenanceWindow> secondCall = scheduler.upcomingWindows(
                2, LocalTime.of(3, 30), Duration.ofMinutes(30), BERLIN, OverlapPolicy.EARLIER);

        assertEquals(firstCall, secondCall);
        assertEquals(LocalTime.of(3, 30), firstCall.get(0).start().atZone(BERLIN).toLocalTime());
        assertEquals(LocalTime.of(3, 30), firstCall.get(1).start().atZone(BERLIN).toLocalTime());
        assertEquals(Duration.ofHours(23), Duration.between(firstCall.get(0).start(), firstCall.get(1).start()));
    }

    @Test
    void validatesDurationAndDayCountAndAllowsZeroDays() {
        MaintenanceScheduler scheduler = scheduler();

        assertEquals(List.of(), scheduler.upcomingWindows(
                0, LocalTime.NOON, Duration.ofMinutes(1), BERLIN, OverlapPolicy.EARLIER));
        assertThrows(IllegalArgumentException.class, () -> scheduler.upcomingWindows(
                -1, LocalTime.NOON, Duration.ofMinutes(1), BERLIN, OverlapPolicy.EARLIER));
        assertThrows(IllegalArgumentException.class, () -> scheduler.nextWindow(
                LocalDate.of(2024, 1, 1), LocalTime.NOON, Duration.ZERO, BERLIN, OverlapPolicy.EARLIER));
    }

    private static MaintenanceScheduler scheduler() {
        return new MaintenanceScheduler(Clock.fixed(
                Instant.parse("2024-03-30T00:00:00Z"), ZoneOffset.UTC));
    }
}
