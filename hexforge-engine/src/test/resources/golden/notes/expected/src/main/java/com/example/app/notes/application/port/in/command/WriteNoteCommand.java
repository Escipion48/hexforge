package com.example.app.notes.application.port.in.command;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;

@Command
public record WriteNoteCommand(AuthenticatedUser requester, String title, String body) {
    public WriteNoteCommand {
        Objects.requireNonNull(requester, "requester should not be null");
        Objects.requireNonNull(title, "title should not be null");
        Objects.requireNonNull(body, "body should not be null");
        if (title.isBlank()) {
            throw new IllegalArgumentException("title should not be blank");
        }
        if (title.length() > 200) {
            throw new IllegalArgumentException("title size should be at most 200");
        }
    }
}
