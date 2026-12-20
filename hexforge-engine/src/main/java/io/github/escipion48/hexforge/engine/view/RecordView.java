package io.github.escipion48.hexforge.engine.view;

import java.util.List;

/**
 * A record: value object, domain event, command or query.
 *
 * @param annotations annotation texts, e.g. {@code @ValueObject}, already imported
 * @param imports qualified names to import
 */
public record RecordView(
        String packageName,
        List<String> imports,
        String javadoc,
        List<String> annotations,
        String name,
        List<FieldView> fields) {

    public RecordView {
        imports = List.copyOf(imports);
        annotations = List.copyOf(annotations);
        fields = List.copyOf(fields);
    }

    /** Record components: {@code String name, int size}. */
    public String components() {
        return String.join(", ", fields.stream().map(f -> f.type() + " " + f.name()).toList());
    }

    public boolean hasCompactConstructor() {
        return fields.stream()
                .anyMatch(f -> f.nullChecked() || f.constrained() || f.copy() != null);
    }

    public boolean hasSensitiveField() {
        return fields.stream().anyMatch(FieldView::sensitive);
    }

    public List<FieldView> patternFields() {
        return fields.stream().filter(f -> f.patternConstant() != null).toList();
    }
}
