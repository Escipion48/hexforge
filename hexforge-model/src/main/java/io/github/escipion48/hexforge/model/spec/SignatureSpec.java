package io.github.escipion48.hexforge.model.spec;

import io.github.escipion48.hexforge.model.SourceLocation;

/** A method signature string such as {@code static void check(UUID id)}. */
public record SignatureSpec(String text, SourceLocation at) {}
