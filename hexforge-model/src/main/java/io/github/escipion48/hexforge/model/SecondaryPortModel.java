package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A {@code @SecondaryPort} storing the aggregate.
 *
 * @param kit empty when only the port is generated
 * @param table empty when the kit decides
 */
public record SecondaryPortModel(
        String name,
        String aggregate,
        Optional<String> kit,
        Optional<String> table,
        String versionColumn,
        List<FinderModel> finders,
        SourceLocation at)
        implements AdapterModel {

    public static final String DEFAULT_VERSION_COLUMN = "version";

    public SecondaryPortModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(aggregate, "aggregate should not be null");
        Objects.requireNonNull(kit, "kit should not be null");
        Objects.requireNonNull(table, "table should not be null");
        Objects.requireNonNull(versionColumn, "versionColumn should not be null");
        finders = List.copyOf(finders);
        Objects.requireNonNull(at, "at should not be null");
    }

    @Override
    public Optional<String> kitId() {
        return kit;
    }

    /** A query method of the port. */
    public record FinderModel(String name, List<String> by, FinderResult returns) {
        public FinderModel {
            by = List.copyOf(by);
        }
    }

    /** What a finder returns. */
    public enum FinderResult {
        OPTIONAL,
        LIST,
        EXISTS
    }
}
