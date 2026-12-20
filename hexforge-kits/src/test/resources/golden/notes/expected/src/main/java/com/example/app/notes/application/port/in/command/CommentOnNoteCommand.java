package com.example.app.notes.application.port.in.command;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;
import java.util.UUID;

@Command
public record CommentOnNoteCommand(AuthenticatedUser requester, UUID id, String text) {
    public CommentOnNoteCommand {
        Objects.requireNonNull(requester, "requester should not be null");
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(text, "text should not be null");
        if (text.isBlank()) {
            throw new IllegalArgumentException("text should not be blank");
        }
        if (text.length() < 1 || text.length() > 2000) {
            throw new IllegalArgumentException("text size should be between 1 and 2000");
        }
    }
}
