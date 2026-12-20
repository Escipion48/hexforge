package com.example.app.notes.application.port.in.command;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;
import java.util.UUID;

@Command
public record PinNoteCommand(AuthenticatedUser requester, UUID id) {
    public PinNoteCommand {
        Objects.requireNonNull(requester, "requester should not be null");
        Objects.requireNonNull(id, "id should not be null");
    }
}
