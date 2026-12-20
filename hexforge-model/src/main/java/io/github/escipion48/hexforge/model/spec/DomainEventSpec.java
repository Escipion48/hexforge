package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A {@code domainEvent}. */
public record DomainEventSpec(
        String name, List<FieldSpec> fields, boolean exposed, SourceLocation at) {

    public DomainEventSpec {
        fields = List.copyOf(fields);
    }
}
