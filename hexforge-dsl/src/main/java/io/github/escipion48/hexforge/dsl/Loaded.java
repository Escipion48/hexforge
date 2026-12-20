package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.Diagnostic;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Result of reading an input file: the value when it could be built, and every diagnostic found,
 * sorted by position.
 *
 * @param value present only when there are no errors
 */
public record Loaded<T>(Optional<T> value, List<Diagnostic> diagnostics) {

    public Loaded {
        Objects.requireNonNull(value, "value should not be null");
        diagnostics = diagnostics.stream().distinct().sorted(Diagnostic.BY_POSITION).toList();
    }

    static <T> Loaded<T> of(T value, List<Diagnostic> diagnostics) {
        boolean hasErrors = diagnostics.stream().anyMatch(Diagnostic::isError);
        return new Loaded<>(hasErrors ? Optional.empty() : Optional.of(value), diagnostics);
    }

    static <T> Loaded<T> failed(List<Diagnostic> diagnostics) {
        return new Loaded<>(Optional.empty(), diagnostics);
    }

    public boolean hasErrors() {
        return diagnostics.stream().anyMatch(Diagnostic::isError);
    }
}
