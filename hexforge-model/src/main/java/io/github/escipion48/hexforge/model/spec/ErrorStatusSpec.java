package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;

/** An {@code errors} entry of the rest kit: exception name (without suffix) and HTTP status. */
public record ErrorStatusSpec(String name, int status, SourceLocation at) {}
