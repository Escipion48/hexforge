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
        ImportList importList,
        String javadoc,
        List<String> annotations,
        String name,
        List<FieldView> fields) {

    public RecordView {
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

    /**
     * Body of {@code toString()} masking sensitive fields, with adjacent literals merged: {@code
     * "Login[username=" + username + ", password=****]"}.
     */
    public String toStringExpression() {
        StringBuilder expression = new StringBuilder("\"").append(name).append('[');
        boolean inLiteral = true;
        for (int i = 0; i < fields.size(); i++) {
            FieldView field = fields.get(i);
            if (!inLiteral) {
                expression.append(" + \"");
                inLiteral = true;
            }
            expression.append(i == 0 ? "" : ", ").append(field.name()).append('=');
            if (field.sensitive() && !field.nullable()) {
                expression.append("****");
            } else {
                expression.append("\" + ").append(field.toStringValue());
                inLiteral = false;
            }
        }
        expression.append(inLiteral ? "]\"" : " + \"]\"");
        return expression.toString();
    }

    public boolean hasSensitiveField() {
        return fields.stream().anyMatch(FieldView::sensitive);
    }

    public List<FieldView> patternFields() {
        return fields.stream().filter(f -> f.patternConstant() != null).toList();
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
