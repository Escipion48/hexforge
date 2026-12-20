package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.List;

/** A {@code persistence.finders} entry. */
public record FinderSpec(String name, List<String> by, String returns, SourceLocation at) {

    public FinderSpec {
        by = List.copyOf(by);
    }
}
