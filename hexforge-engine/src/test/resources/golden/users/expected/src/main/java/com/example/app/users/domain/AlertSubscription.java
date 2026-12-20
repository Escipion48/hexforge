package com.example.app.users.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.time.DayOfWeek;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.Set;

@ValueObject
public record AlertSubscription(
        Set<Long> lines,
        ZonedDateTime startTime,
        ZonedDateTime endTime,
        Set<DayOfWeek> daysOfTheWeek,
        ZonedDateTime expiration) {
    public AlertSubscription {
        Objects.requireNonNull(lines, "lines should not be null");
        Objects.requireNonNull(startTime, "startTime should not be null");
        Objects.requireNonNull(endTime, "endTime should not be null");
        Objects.requireNonNull(daysOfTheWeek, "daysOfTheWeek should not be null");
        Objects.requireNonNull(expiration, "expiration should not be null");

        lines = Set.copyOf(lines);
        daysOfTheWeek = Set.copyOf(daysOfTheWeek);
    }
}
