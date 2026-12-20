package com.example.app.catalog.application.port.in.query;

import org.jmolecules.architecture.cqrs.QueryModel;

import java.util.Objects;
import java.util.UUID;

@QueryModel
public record GetProductByIdQuery(UUID id) {
    public GetProductByIdQuery {
        Objects.requireNonNull(id, "id should not be null");
    }
}
