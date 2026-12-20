package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.dsl.TypeParser.ParsedType;
import io.github.escipion48.hexforge.model.MethodModel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Parses Java-like method signatures: {@code [static] [ReturnType] name(Type param, ...)}. No
 * return type, or {@code void}, means void.
 */
final class SignatureParser {

    private static final String STATIC = "static";

    private final TypeParser types;

    SignatureParser(TypeParser types) {
        this.types = types;
    }

    MethodModel parse(String text) throws InvalidSpecException {
        String signature = text.strip();
        int open = signature.indexOf('(');
        if (open < 0 || !signature.endsWith(")")) {
            throw syntax(text, "expected [static] [ReturnType] name(Type param, ...)");
        }
        Identifiers.Trailing head =
                Identifiers.trailingMemberName(signature.substring(0, open).strip())
                        .orElseThrow(() ->
                                syntax(
                                        text,
                                        "expected [static] [ReturnType] name(...) with a"
                                                + " camelCase method name"));
        String beforeName = head.before();
        boolean isStatic =
                beforeName.equals(STATIC)
                        || beforeName.startsWith(STATIC)
                                && Character.isWhitespace(beforeName.charAt(STATIC.length()));
        String returnText = isStatic ? beforeName.substring(STATIC.length()).strip() : beforeName;
        Optional<ParsedType> returnType =
                returnType(returnText.isEmpty() ? null : returnText, text);
        List<MethodModel.Parameter> parameters =
                parameters(signature.substring(open + 1, signature.length() - 1), text);
        return new MethodModel(isStatic, returnType.map(ParsedType::type), head.name(), parameters);
    }

    private Optional<ParsedType> returnType(String text, String signature)
            throws InvalidSpecException {
        if (text == null || text.strip().equals("void")) {
            return Optional.empty();
        }
        ParsedType type = types.parse(text);
        if (type.nullable()) {
            throw syntax(
                    signature,
                    "return types cannot be nullable; return Optional values"
                            + " from the method body instead");
        }
        return Optional.of(type);
    }

    private List<MethodModel.Parameter> parameters(String text, String signature)
            throws InvalidSpecException {
        List<MethodModel.Parameter> parameters = new ArrayList<>();
        if (text.isBlank()) {
            return parameters;
        }
        Set<String> names = new HashSet<>();
        for (String part : splitTopLevel(text)) {
            Optional<Identifiers.Trailing> parameter =
                    Identifiers.trailingMemberName(part.strip()).filter(p -> !p.before().isEmpty());
            if (parameter.isEmpty()) {
                throw syntax(signature, "parameter '" + part.strip() + "' should be 'Type name'");
            }
            String name = parameter.get().name();
            if (!names.add(name)) {
                throw syntax(signature, "parameter '" + name + "' is declared twice");
            }
            ParsedType type = types.parse(parameter.get().before());
            parameters.add(new MethodModel.Parameter(name, type.type(), type.nullable()));
        }
        return parameters;
    }

    private static List<String> splitTopLevel(String text) {
        List<String> parts = new ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '<') {
                depth++;
            } else if (c == '>') {
                depth--;
            } else if (c == ',' && depth == 0) {
                parts.add(text.substring(start, i));
                start = i + 1;
            }
        }
        parts.add(text.substring(start));
        return parts;
    }

    private static InvalidSpecException syntax(String text, String detail) {
        return new InvalidSpecException(
                RuleCodes.SIGNATURE_SYNTAX, "invalid signature '" + text.strip() + "': " + detail);
    }
}
