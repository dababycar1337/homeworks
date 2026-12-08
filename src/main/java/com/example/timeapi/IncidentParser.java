package com.example.timeapi;

import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Objects;

public final class IncidentParser {
    private IncidentParser() {
    }

    public static Incident parse(String line) {
        Objects.requireNonNull(line, "line must not be null");
        String[] fields = line.split(";", -1);
        if (fields.length != 4) {
            throw new IllegalArgumentException("Incident line must contain exactly four fields");
        }

        String id = fields[0].trim();
        String service = fields[1].trim();
        String startedAt = fields[2].trim();
        String resolvedAt = fields[3].trim();
        if (id.isEmpty() || service.isEmpty() || startedAt.isEmpty() || resolvedAt.isEmpty()) {
            throw new IllegalArgumentException("Incident fields must not be empty");
        }

        try {
            return new Incident(id, service, Instant.parse(startedAt), Instant.parse(resolvedAt));
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Incident timestamps must be valid ISO-8601 instants", exception);
        }
    }
}
