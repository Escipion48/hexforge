package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.view.FieldView;
import io.github.escipion48.hexforge.model.Constraints;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.TypeRef;
import java.util.Locale;
import java.util.Optional;
import java.util.OptionalLong;

/** Builds {@link FieldView}s: type text, checks and copies of a field. */
public final class Fields {

    /** Whether the field is stored in a record or in a class (aggregate, entity). */
    public enum Holder {
        RECORD,
        CLASS
    }

    private Fields() {}

    public static FieldView view(FieldModel field, Imports imports, Holder holder) {
        Constraints constraints = field.constraints();
        TypeRef type = field.type();
        boolean primitive =
                type instanceof TypeRef.Scalar(ScalarType scalar) && scalar.isPrimitive();
        Optional<String> pattern = constraints.pattern();
        return new FieldView(
                field.name(),
                imports.type(type, field.nullable()),
                field.nullable(),
                !field.nullable() && !primitive,
                copy(type, imports),
                holder == Holder.CLASS ? mutableCopy(type, imports) : null,
                constraints.notBlank(),
                boxed(constraints.min()),
                boxed(constraints.max()),
                type.is(ScalarType.BIG_DECIMAL),
                boxed(constraints.sizeMin()),
                boxed(constraints.sizeMax()),
                sizeAccessor(constraints, type),
                pattern.map(p -> constant(field.name()) + "_PATTERN").orElse(null),
                pattern.map(Fields::literal).orElse(null),
                field.sensitive(),
                field.getterName());
    }

    /** {@code List.copyOf} or {@code Set.copyOf} for collections, null otherwise. */
    private static String copy(TypeRef type, Imports imports) {
        if (type instanceof TypeRef.Collection(var kind, var _)) {
            return imports.use("java.util." + kind.javaName()) + ".copyOf";
        }
        return null;
    }

    /** {@code ArrayList} or {@code LinkedHashSet} for collections kept by classes. */
    private static String mutableCopy(TypeRef type, Imports imports) {
        if (type instanceof TypeRef.Collection(var kind, var _)) {
            String mutable =
                    kind == TypeRef.CollectionKind.LIST
                            ? "java.util.ArrayList"
                            : "java.util.LinkedHashSet";
            return imports.use(mutable);
        }
        return null;
    }

    /** {@code length()} for strings and {@code size()} for collections with a size bound. */
    private static String sizeAccessor(Constraints constraints, TypeRef type) {
        if (constraints.sizeMin().isEmpty() && constraints.sizeMax().isEmpty()) {
            return null;
        }
        return type.is(ScalarType.STRING) ? "length()" : "size()";
    }

    private static Long boxed(OptionalLong value) {
        return value.isPresent() ? value.getAsLong() : null;
    }

    /** {@code createdAt} to {@code CREATED_AT}. */
    public static String constant(String camelCase) {
        return camelCase.replaceAll("([a-z0-9])([A-Z])", "$1_$2").toUpperCase(Locale.ROOT);
    }

    /** A Java string literal with escapes. */
    public static String literal(String text) {
        StringBuilder literal = new StringBuilder("\"");
        for (char c : text.toCharArray()) {
            switch (c) {
                case '\\' -> literal.append("\\\\");
                case '"' -> literal.append("\\\"");
                case '\n' -> literal.append("\\n");
                case '\t' -> literal.append("\\t");
                case '\r' -> literal.append("\\r");
                default -> literal.append(c);
            }
        }
        return literal.append('"').toString();
    }
}
