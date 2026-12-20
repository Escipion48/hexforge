package io.github.escipion48.hexforge.engine.view;

import java.util.ArrayList;
import java.util.List;

/**
 * An aggregate root or an entity (GENERATED_CODE.md, "Aggregates and entities").
 *
 * @param generatedIdentity the identity is a UUID created in {@code create}
 * @param updateFields parameters of {@code update(...)}, empty when no {@code crud: update}
 */
public record ClassView(
        String packageName,
        ImportList importList,
        List<String> annotations,
        String name,
        boolean lombok,
        FieldView identity,
        String identityAnnotation,
        boolean versioned,
        List<FieldView> fields,
        boolean generatedIdentity,
        List<FieldView> updateFields,
        List<MethodView> behaviors) {

    public ClassView {
        annotations = List.copyOf(annotations);
        fields = List.copyOf(fields);
        updateFields = List.copyOf(updateFields);
        behaviors = List.copyOf(behaviors);
    }

    /** Identity and fields, in constructor order (version excluded). */
    public List<FieldView> stateFields() {
        List<FieldView> all = new ArrayList<>();
        all.add(identity);
        all.addAll(fields);
        return all;
    }

    public List<FieldView> patternFields() {
        return stateFields().stream().filter(f -> f.patternConstant() != null).toList();
    }

    /** Parameters of the private constructor and of {@code reconstitute}. */
    public String constructorParameters() {
        List<String> parameters = new ArrayList<>();
        parameters.add(identity.type() + " " + identity.name());
        if (versioned) {
            parameters.add("Long version");
        }
        fields.forEach(f -> parameters.add(f.type() + " " + f.name()));
        return String.join(", ", parameters);
    }

    /** Arguments of {@code reconstitute} passed to the constructor. */
    public String constructorArguments() {
        List<String> arguments = new ArrayList<>();
        arguments.add(identity.name());
        if (versioned) {
            arguments.add("version");
        }
        fields.forEach(f -> arguments.add(f.name()));
        return String.join(", ", arguments);
    }

    /**
     * Parameters of {@code create}: the fields, plus the identity first when it is not generated.
     */
    public String createParameters() {
        List<String> parameters = new ArrayList<>();
        if (!generatedIdentity) {
            parameters.add(identity.type() + " " + identity.name());
        }
        fields.forEach(f -> parameters.add(f.type() + " " + f.name()));
        return String.join(", ", parameters);
    }

    /** Arguments {@code create} passes to the constructor. */
    public String createArguments() {
        List<String> arguments = new ArrayList<>();
        arguments.add(generatedIdentity ? "UUID.randomUUID()" : identity.name());
        if (versioned) {
            arguments.add("null");
        }
        fields.forEach(f -> arguments.add(f.name()));
        return String.join(", ", arguments);
    }

    public String updateParameters() {
        return String.join(
                ", ", updateFields.stream().map(f -> f.type() + " " + f.name()).toList());
    }

    /** Getters written explicitly: all without Lombok, only defensive collection copies with it. */
    public List<FieldView> explicitGetters() {
        return stateFields().stream().filter(f -> !lombok || f.mutableCopy() != null).toList();
    }

    /** Qualified names to import, read at render time. */
    public List<String> imports() {
        return importList.all();
    }
}
