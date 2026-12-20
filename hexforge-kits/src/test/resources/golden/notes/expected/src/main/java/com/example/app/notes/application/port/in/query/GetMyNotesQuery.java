package com.example.app.notes.application.port.in.query;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.architecture.cqrs.QueryModel;

import java.util.Objects;

@QueryModel
public record GetMyNotesQuery(AuthenticatedUser requester) {
    public GetMyNotesQuery {
        Objects.requireNonNull(requester, "requester should not be null");
    }
}
