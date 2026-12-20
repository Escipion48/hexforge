package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A {@code primaryAdapter}. {@code path} is null when absent; kit keys are empty when absent. */
public record PrimaryAdapterSpec(
        String name,
        String kit,
        String path,
        List<EndpointSpec> endpoints,
        List<ErrorStatusSpec> errors,
        List<CustomRecordSpec> requests,
        List<CustomRecordSpec> responses,
        SourceLocation at) {

    public PrimaryAdapterSpec {
        endpoints = List.copyOf(endpoints);
        errors = List.copyOf(errors);
        requests = List.copyOf(requests);
        responses = List.copyOf(responses);
    }
}
