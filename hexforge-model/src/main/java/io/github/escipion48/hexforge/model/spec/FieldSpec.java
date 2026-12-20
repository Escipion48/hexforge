package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;

/**
 * A field: {@code name: Type} or {@code name: { type: Type, notBlank: true, ... }}. Constraint
 * values are null when absent.
 */
public record FieldSpec(
        String name,
        String type,
        boolean notBlank,
        Long min,
        Long max,
        Long sizeMin,
        Long sizeMax,
        String pattern,
        boolean sensitive,
        SourceLocation at) {

    /** A field written in shorthand form, without constraints. */
    public static FieldSpec of(String name, String type, SourceLocation at) {
        return new FieldSpec(name, type, false, null, null, null, null, null, false, at);
    }

    public boolean hasSize() {
        return sizeMin != null || sizeMax != null;
    }
}
