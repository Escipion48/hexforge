package io.github.escipion48.hexforge.model;

import java.util.List;

/** The module's {@code @AggregateRoot}. */
public record AggregateRootModel(
        String name,
        FieldModel identity,
        boolean versioned,
        List<FieldModel> fields,
        List<MethodModel> behaviors) {

    public AggregateRootModel {
        fields = List.copyOf(fields);
        behaviors = List.copyOf(behaviors);
    }
}
