package com.example.app.catalog.application.port.in.command;

import com.example.app.catalog.domain.Money;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;
import java.util.UUID;

@Command
public record UpdateProductCommand(UUID id, String name, String description, Money price) {
    public UpdateProductCommand {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(price, "price should not be null");
        if (name.isBlank()) {
            throw new IllegalArgumentException("name should not be blank");
        }
        if (name.length() > 120) {
            throw new IllegalArgumentException("name size should be at most 120");
        }
    }
}
