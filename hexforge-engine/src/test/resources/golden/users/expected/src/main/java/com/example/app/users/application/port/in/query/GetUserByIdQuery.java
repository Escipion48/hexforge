package com.example.app.users.application.port.in.query;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.architecture.cqrs.QueryModel;

import java.util.Objects;
import java.util.UUID;

@QueryModel
public record GetUserByIdQuery(AuthenticatedUser requester, UUID id) {
    public GetUserByIdQuery {
        Objects.requireNonNull(requester, "requester should not be null");
        Objects.requireNonNull(id, "id should not be null");
    }
}
