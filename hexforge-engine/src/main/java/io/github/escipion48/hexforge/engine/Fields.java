package io.github.escipion48.hexforge.engine;

import io.github.escipion48.hexforge.engine.view.FieldView;
import io.github.escipion48.hexforge.model.Constraints;
import io.github.escipion48.hexforge.model.FieldModel;
import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.TypeRef;
import java.util.Locale;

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
        boolean bigDecimal =
                type instanceof TypeRef.Scalar(ScalarType scalar)
                        && scalar == ScalarType.BIG_DECIMAL;
        String copy = null;
        String mutableCopy = null;
        if (type instanceof TypeRef.Collection(var kind, var element)) {
            copy = imports.use("java.util." + kind.javaName()) + ".copyOf";
            mutableCopy =
                    imports.use(
                            kind == TypeRef.CollectionKind.LIST
                                    ? "java.util.ArrayList"
                                    : "java.util.LinkedHashSet");
        }
        boolean sized = constraints.sizeMin().isPresent() || constraints.sizeMax().isPresent();
        String patternConstant = null;
        String patternLiteral = null;
        if (constraints.pattern().isPresent()) {
            patternConstant = constant(field.name()) + "_PATTERN";
            patternLiteral = literal(constraints.pattern().get());
        }
        boolean isString =
                type instanceof TypeRef.Scalar(ScalarType scalar) && scalar == ScalarType.STRING;
        return new FieldView(
                field.name(),
                imports.type(type, field.nullable()),
                field.nullable(),
                !field.nullable() && !primitive,
                copy,
                holder == Holder.CLASS ? mutableCopy : null,
                constraints.notBlank(),
                constraints.min().isPresent() ? constraints.min().getAsLong() : null,
                constraints.max().isPresent() ? constraints.max().getAsLong() : null,
                bigDecimal,
                constraints.sizeMin().isPresent() ? constraints.sizeMin().getAsLong() : null,
                constraints.sizeMax().isPresent() ? constraints.sizeMax().getAsLong() : null,
                sized ? (isString ? "length()" : "size()") : null,
                patternConstant,
                patternLiteral,
                field.sensitive(),
                field.getterName());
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
