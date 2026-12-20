package io.github.escipion48.hexforge.model;

import java.util.Locale;

/** Severity of a {@link Diagnostic}. Errors stop generation; warnings do not. */
public enum Severity {
    ERROR,
    WARNING;

    String label() {
        return name().toLowerCase(Locale.ROOT);
    }
}
