package com.example.app.catalog.application.port.in.command;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;
import java.util.UUID;

@Command
public record DeleteProductCommand(UUID id) {
    public DeleteProductCommand {
        Objects.requireNonNull(id, "id should not be null");
    }
}
