package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * Imports of a file, read when the template renders, so every type registered while the view was
 * being built is included whatever the order of construction.
 */
@FunctionalInterface
public interface ImportList {

    /** Qualified names to import, sorted. */
    List<String> all();
}
