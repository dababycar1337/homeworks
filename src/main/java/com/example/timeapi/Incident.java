package com.example.timeapi;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

public record Incident(String id, String service, Instant startedAt, Instant resolvedAt) {
    public Incident {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Incident id must not be blank");
        }
        if (service == null || service.isBlank()) {
            throw new IllegalArgumentException("Service name must not be blank");
        }
        Objects.requireNonNull(startedAt, "startedAt must not be null");
        Objects.requireNonNull(resolvedAt, "resolvedAt must not be null");
        if (resolvedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("resolvedAt must not be before startedAt");
        }
    }

    public Duration duration() {
        return Duration.between(startedAt, resolvedAt);
    }
}
