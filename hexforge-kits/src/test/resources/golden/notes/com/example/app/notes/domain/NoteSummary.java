package com.example.app.notes.domain;

import org.jmolecules.ddd.annotation.ValueObject;

import java.util.Objects;
import java.util.UUID;

@ValueObject
public record NoteSummary(UUID id, String title, boolean pinned) {
    public NoteSummary {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(title, "title should not be null");
    }
}
