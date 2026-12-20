package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.Diagnostic;
import io.github.escipion48.hexforge.model.SourceLocation;
import java.util.ArrayList;
import java.util.List;

/** Collects the diagnostics of one file. */
final class Diagnostics {

    private final List<Diagnostic> diagnostics = new ArrayList<>();

    void error(String code, String message, SourceLocation at) {
        diagnostics.add(Diagnostic.error(code, message, at));
    }

    List<Diagnostic> all() {
        return List.copyOf(diagnostics);
    }
}
