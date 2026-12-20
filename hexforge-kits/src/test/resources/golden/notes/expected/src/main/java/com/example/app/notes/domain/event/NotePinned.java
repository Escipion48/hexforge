package com.example.app.notes.domain.event;

import org.jmolecules.event.annotation.DomainEvent;
import org.springframework.modulith.NamedInterface;

import java.util.Objects;
import java.util.UUID;

@DomainEvent
@NamedInterface("events")
public record NotePinned(UUID noteId, UUID ownerId) {
    public NotePinned {
        Objects.requireNonNull(noteId, "noteId should not be null");
        Objects.requireNonNull(ownerId, "ownerId should not be null");
    }
}
