package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A {@code valueObject}: an enum when {@code values} is not empty, a record otherwise. */
public record ValueObjectSpec(
        String name, List<String> values, List<FieldSpec> fields, SourceLocation at) {

    public ValueObjectSpec {
        values = List.copyOf(values);
        fields = List.copyOf(fields);
    }

    public boolean isEnum() {
        return !values.isEmpty();
    }
}
