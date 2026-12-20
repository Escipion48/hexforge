package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A file with one small type and no fields: enum, exception or {@code package-info}.
 *
 * @param values enum constants; for a not-found exception, the identity type text
 */
public record SimpleTypeView(
        String packageName,
        ImportList importList,
        List<String> annotations,
        String name,
        List<String> values,
        String text) {

    public SimpleTypeView {
        annotations = List.copyOf(annotations);
        values = List.copyOf(values);
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
