package com.example.app.notes.domain.event;

import org.jmolecules.event.annotation.DomainEvent;

import java.util.Objects;
import java.util.UUID;

@DomainEvent
public record CommentAdded(UUID noteId, UUID commentId) {
    public CommentAdded {
        Objects.requireNonNull(noteId, "noteId should not be null");
        Objects.requireNonNull(commentId, "commentId should not be null");
    }
}
