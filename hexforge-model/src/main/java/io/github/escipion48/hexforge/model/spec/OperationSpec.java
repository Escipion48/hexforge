package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/**
 * A {@code command} or {@code queryModel}. {@code returns} and {@code crud} are null when absent.
 *
 * @param throwsNames exception names without the {@code Exception} suffix
 */
public record OperationSpec(
        String name,
        List<FieldSpec> fields,
        String returns,
        String crud,
        List<String> throwsNames,
        SourceLocation at) {

    public OperationSpec {
        fields = List.copyOf(fields);
        throwsNames = List.copyOf(throwsNames);
    }
}
