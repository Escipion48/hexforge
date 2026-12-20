package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;

/**
 * A custom request or response of the rest kit.
 *
 * @param source operation name (request) or type name (response) it is built from
 * @param fields the fields it keeps, in the declared order
 */
public record CustomRecordModel(
        String name, String source, List<String> fields, SourceLocation at) {

    public CustomRecordModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(source, "source should not be null");
        fields = List.copyOf(fields);
        Objects.requireNonNull(at, "at should not be null");
    }
}
