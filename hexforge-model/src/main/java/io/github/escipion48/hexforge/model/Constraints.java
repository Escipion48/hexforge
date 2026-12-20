package io.github.escipion48.hexforge.model;

import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;

/** Structural constraints of a field. They become checks, Bean Validation and tests. */
public record Constraints(
        boolean notBlank,
        OptionalLong min,
        OptionalLong max,
        OptionalLong sizeMin,
        OptionalLong sizeMax,
        Optional<String> pattern) {

    public static final Constraints NONE =
            new Constraints(
                    false,
                    OptionalLong.empty(),
                    OptionalLong.empty(),
                    OptionalLong.empty(),
                    OptionalLong.empty(),
                    Optional.empty());

    public Constraints {
        Objects.requireNonNull(min, "min should not be null");
        Objects.requireNonNull(max, "max should not be null");
        Objects.requireNonNull(sizeMin, "sizeMin should not be null");
        Objects.requireNonNull(sizeMax, "sizeMax should not be null");
        Objects.requireNonNull(pattern, "pattern should not be null");
    }

    public boolean isEmpty() {
        return equals(NONE);
    }
}
