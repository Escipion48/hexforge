package io.github.escipion48.hexforge.model;

import java.util.Objects;

/**
 * A resolved field.
 *
 * @param sensitive never printed by generated code (masked in {@code toString}, never logged)
 * @param nullable written with the {@code ?} suffix; otherwise generated code checks it is not null
 */
public record FieldModel(
        String name, TypeRef type, boolean nullable, Constraints constraints, boolean sensitive) {

    public FieldModel {
        Objects.requireNonNull(name, "name should not be null");
        Objects.requireNonNull(type, "type should not be null");
        Objects.requireNonNull(constraints, "constraints should not be null");
    }

    /**
     * Getter name: {@code getName}, or {@code isName} for a non-nullable {@code boolean} (as
     * Lombok).
     */
    public String getterName() {
        String prefix = type.is(ScalarType.BOOLEAN) && !nullable ? "is" : "get";
        return prefix + Character.toUpperCase(name.charAt(0)) + name.substring(1);
    }
}
