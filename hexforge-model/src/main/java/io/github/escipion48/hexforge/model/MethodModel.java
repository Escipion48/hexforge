package io.github.escipion48.hexforge.model;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * A behaviour or domain service method. Its body is always left for TDD.
 *
 * @param returnType empty for {@code void}
 */
public record MethodModel(
        boolean isStatic, Optional<TypeRef> returnType, String name, List<Parameter> parameters) {

    public MethodModel {
        Objects.requireNonNull(returnType, "returnType should not be null");
        Objects.requireNonNull(name, "name should not be null");
        parameters = List.copyOf(parameters);
    }

    /** A method parameter. */
    public record Parameter(String name, TypeRef type, boolean nullable) {

        public Parameter {
            Objects.requireNonNull(name, "name should not be null");
            Objects.requireNonNull(type, "type should not be null");
        }
    }
}
