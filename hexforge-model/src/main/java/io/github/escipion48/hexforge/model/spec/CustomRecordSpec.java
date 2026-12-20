package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/**
 * A custom request ({@code for}: operation) or response ({@code from}: type) of the rest kit.
 *
 * @param source the operation or type it is built from
 */
public record CustomRecordSpec(String name, String source, List<String> fields, SourceLocation at) {

    public CustomRecordSpec {
        fields = List.copyOf(fields);
    }
}
