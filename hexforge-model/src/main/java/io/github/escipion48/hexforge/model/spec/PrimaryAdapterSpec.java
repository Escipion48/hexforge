package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A {@code primaryAdapter}. {@code path} is null when absent. */
public record PrimaryAdapterSpec(
        String name, String kit, String path, List<EndpointSpec> endpoints, SourceLocation at) {

    public PrimaryAdapterSpec {
        endpoints = List.copyOf(endpoints);
    }
}
