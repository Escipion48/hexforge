package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A domain {@code service}. */
public record ServiceSpec(String name, List<SignatureSpec> methods, SourceLocation at) {

    public ServiceSpec {
        methods = List.copyOf(methods);
    }
}
