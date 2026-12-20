package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/**
 * A {@code secondaryPort}. {@code kit}, {@code table} and {@code versionColumn} are null when
 * absent.
 */
public record SecondaryPortSpec(
        String name,
        String aggregate,
        String kit,
        String table,
        String versionColumn,
        List<FinderSpec> finders,
        SourceLocation at) {

    public SecondaryPortSpec {
        finders = List.copyOf(finders);
    }
}
