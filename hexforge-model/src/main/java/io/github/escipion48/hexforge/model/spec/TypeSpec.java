package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/**
 * An {@code aggregateRoot} or {@code entity}. {@code version} is always false for entities.
 *
 * @param identity the {@code @Identity} field
 */
public record TypeSpec(
        String name,
        FieldSpec identity,
        boolean version,
        List<FieldSpec> fields,
        List<SignatureSpec> behaviors,
        SourceLocation at) {

    public TypeSpec {
        fields = List.copyOf(fields);
        behaviors = List.copyOf(behaviors);
    }
}
