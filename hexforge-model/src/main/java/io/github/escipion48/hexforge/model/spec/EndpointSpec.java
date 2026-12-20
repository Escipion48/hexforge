package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;

/** An {@code endpoints} entry. {@code status} is null when absent. */
public record EndpointSpec(
        String method,
        String path,
        String handles,
        Integer status,
        String access,
        SourceLocation at) {}
