package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A file with one small type and no fields: enum, exception or {@code package-info}.
 *
 * @param values enum constants; for a not-found exception, the identity type text
 */
public record SimpleTypeView(
        String packageName,
        List<String> imports,
        List<String> annotations,
        String name,
        List<String> values,
        String text) {

    public SimpleTypeView {
        imports = List.copyOf(imports);
        annotations = List.copyOf(annotations);
        values = List.copyOf(values);
    }
}
