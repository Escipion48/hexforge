package io.github.escipion48.hexforge.model;

import java.util.List;

/**
 * A {@code @DomainEvent} record.
 *
 * @param exposed published to other modules through a {@code @NamedInterface}
 */
public record DomainEventModel(String name, List<FieldModel> fields, boolean exposed) {

    public DomainEventModel {
        fields = List.copyOf(fields);
    }
}
