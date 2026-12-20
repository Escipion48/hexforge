package io.github.escipion48.hexforge.model;

import java.util.Comparator;
import java.util.Objects;

/**
 * A problem found while reading or validating an input file.
 *
 * @param severity error or warning
 * @param code stable kebab-case identifier of the rule, e.g. {@code unknown-type}
 * @param message readable explanation
 * @param location where the problem is
 */
public record Diagnostic(Severity severity, String code, String message, SourceLocation location) {

    /** Orders diagnostics by file, line, column and code so output is deterministic. */
    public static final Comparator<Diagnostic> BY_POSITION =
            Comparator.comparing((Diagnostic d) -> d.location().source())
                    .thenComparingInt(d -> d.location().line())
                    .thenComparingInt(d -> d.location().column())
                    .thenComparing(Diagnostic::code)
                    .thenComparing(Diagnostic::message);

    public Diagnostic {
        Objects.requireNonNull(severity, "severity should not be null");
        Objects.requireNonNull(code, "code should not be null");
        Objects.requireNonNull(message, "message should not be null");
        Objects.requireNonNull(location, "location should not be null");
    }

    public static Diagnostic error(String code, String message, SourceLocation location) {
        return new Diagnostic(Severity.ERROR, code, message, location);
    }

    public static Diagnostic warning(String code, String message, SourceLocation location) {
        return new Diagnostic(Severity.WARNING, code, message, location);
    }

    public boolean isError() {
        return severity == Severity.ERROR;
    }

    /** Compiler-like format: {@code file:line:column: error: message [code]}. */
    public String format() {
        return location + ": " + severity.label() + ": " + message + " [" + code + "]";
    }
}
