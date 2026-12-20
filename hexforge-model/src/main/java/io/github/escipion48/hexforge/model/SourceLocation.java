package io.github.escipion48.hexforge.model;

import java.util.Objects;

/**
 * Position in a source file. Lines and columns start at 1; {@code 0} means unknown.
 *
 * @param source file name as shown to the user
 * @param line 1-based line, or 0 when unknown
 * @param column 1-based column, or 0 when unknown
 */
public record SourceLocation(String source, int line, int column) {

    public SourceLocation {
        Objects.requireNonNull(source, "source should not be null");
        if (line < 0 || column < 0) {
            throw new IllegalArgumentException("line and column should not be negative");
        }
    }

    /** Location of a whole file, without line information. */
    public static SourceLocation of(String source) {
        return new SourceLocation(source, 0, 0);
    }

    @Override
    public String toString() {
        if (line == 0) {
            return source;
        }
        return source + ":" + line + ":" + column;
    }
}
