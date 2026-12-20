package io.github.escipion48.hexforge.model;

import java.util.List;

/** An {@code @Entity} inside the aggregate. */
public record EntityModel(
        String name, FieldModel identity, List<FieldModel> fields, List<MethodModel> behaviors) {

    public EntityModel {
        fields = List.copyOf(fields);
        behaviors = List.copyOf(behaviors);
    }
}
