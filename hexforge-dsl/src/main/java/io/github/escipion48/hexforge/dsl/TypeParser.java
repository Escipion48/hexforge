package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.model.ScalarType;
import io.github.escipion48.hexforge.model.TypeRef;
import io.github.escipion48.hexforge.model.TypeRef.CollectionKind;
import io.github.escipion48.hexforge.model.TypeRef.DeclaredKind;
import io.github.escipion48.hexforge.model.TypeRef.PageKind;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Parses and resolves type expressions:
 *
 * <pre>
 * type      := base '?'?
 * base      := scalar | 'Pageable' | DeclaredName | 'ext:' qualified.Name
 *            | ('List' | 'Set' | 'PagedResponse' | 'SliceResponse') '&lt;' base '&gt;'
 * </pre>
 */
final class TypeParser {

    static final String TYPE_SYNTAX = "type-syntax";
    static final String UNKNOWN_TYPE = "unknown-type";

    private static final Pattern QUALIFIED =
            Pattern.compile("[a-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*\\.[A-Z][A-Za-z0-9_]*");
    private static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z_][A-Za-z0-9_]*");

    private final Map<String, DeclaredKind> declared;

    /**
     * @param declared types declared in the module, by name
     */
    TypeParser(Map<String, DeclaredKind> declared) {
        this.declared = Map.copyOf(declared);
    }

    /** A parsed type and whether it was written with the {@code ?} suffix. */
    record ParsedType(TypeRef type, boolean nullable) {}

    ParsedType parse(String text) throws InvalidSpecException {
        String expression = text.strip();
        boolean nullable = expression.endsWith("?");
        if (nullable) {
            expression = expression.substring(0, expression.length() - 1).strip();
        }
        if (expression.isEmpty()) {
            throw syntax(text, "a type is expected");
        }
        Cursor cursor = new Cursor(expression, text);
        TypeRef type = base(cursor);
        cursor.skipSpaces();
        if (!cursor.atEnd()) {
            throw syntax(text, "unexpected '" + cursor.rest() + "'");
        }
        return new ParsedType(type, nullable);
    }

    private TypeRef base(Cursor cursor) throws InvalidSpecException {
        cursor.skipSpaces();
        if (cursor.consume("ext:")) {
            String qualified =
                    cursor.takeWhile(c -> Character.isLetterOrDigit(c) || c == '_' || c == '.');
            if (!QUALIFIED.matcher(qualified).matches()) {
                throw syntax(
                        cursor.original,
                        "'ext:"
                                + qualified
                                + "' is not a fully qualified type name"
                                + " (package in lower case, class in PascalCase)");
            }
            return new TypeRef.External(qualified);
        }
        String name = cursor.takeWhile(c -> Character.isLetterOrDigit(c) || c == '_');
        if (!IDENTIFIER.matcher(name).matches()) {
            throw syntax(cursor.original, "a type name is expected at '" + cursor.rest() + "'");
        }
        cursor.skipSpaces();
        if (cursor.peek('<')) {
            return generic(name, cursor);
        }
        return simple(name, cursor.original);
    }

    private TypeRef generic(String name, Cursor cursor) throws InvalidSpecException {
        cursor.consume("<");
        TypeRef element = base(cursor);
        cursor.skipSpaces();
        if (!cursor.consume(">")) {
            throw syntax(cursor.original, "'>' is expected after the type argument of " + name);
        }
        return switch (name) {
            case "List" -> new TypeRef.Collection(CollectionKind.LIST, element);
            case "Set" -> new TypeRef.Collection(CollectionKind.SET, element);
            case "PagedResponse" -> new TypeRef.PageResult(PageKind.PAGED, element);
            case "SliceResponse" -> new TypeRef.PageResult(PageKind.SLICE, element);
            default ->
                    throw new InvalidSpecException(
                            UNKNOWN_TYPE,
                            "'"
                                    + name
                                    + "' does not take a type argument; generic types are"
                                    + " List, Set, PagedResponse and SliceResponse");
        };
    }

    private TypeRef simple(String name, String original) throws InvalidSpecException {
        Optional<ScalarType> scalar = ScalarType.fromKeyword(name);
        if (scalar.isPresent()) {
            return new TypeRef.Scalar(scalar.get());
        }
        if (name.equals("Pageable")) {
            return new TypeRef.PageRequest();
        }
        DeclaredKind kind = declared.get(name);
        if (kind != null) {
            return new TypeRef.Declared(name, kind);
        }
        if (name.equals("List")
                || name.equals("Set")
                || name.equals("PagedResponse")
                || name.equals("SliceResponse")) {
            throw syntax(original, name + " needs a type argument, e.g. " + name + "<String>");
        }
        throw new InvalidSpecException(
                UNKNOWN_TYPE,
                "unknown type '"
                        + name
                        + "': not a scalar, nor a type of this module; use ext:<qualified.Name>"
                        + " for types of other modules");
    }

    private static InvalidSpecException syntax(String text, String detail) {
        return new InvalidSpecException(
                TYPE_SYNTAX, "invalid type '" + text.strip() + "': " + detail);
    }

    private static final class Cursor {
        private final String text;
        private final String original;
        private int position;

        private Cursor(String text, String original) {
            this.text = text;
            this.original = original;
        }

        boolean atEnd() {
            return position >= text.length();
        }

        boolean peek(char c) {
            return !atEnd() && text.charAt(position) == c;
        }

        boolean consume(String token) {
            if (text.startsWith(token, position)) {
                position += token.length();
                return true;
            }
            return false;
        }

        void skipSpaces() {
            while (!atEnd() && text.charAt(position) == ' ') {
                position++;
            }
        }

        String takeWhile(java.util.function.IntPredicate accept) {
            int start = position;
            while (!atEnd() && accept.test(text.charAt(position))) {
                position++;
            }
            return text.substring(start, position);
        }

        String rest() {
            return text.substring(position);
        }
    }
}
