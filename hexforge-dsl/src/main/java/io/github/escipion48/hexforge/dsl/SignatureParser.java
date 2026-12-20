package io.github.escipion48.hexforge.dsl;

import io.github.escipion48.hexforge.dsl.TypeParser.ParsedType;
import io.github.escipion48.hexforge.model.MethodModel;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parses Java-like method signatures: {@code [static] [ReturnType] name(Type param, ...)}. No
 * return type, or {@code void}, means void.
 */
final class SignatureParser {

    static final String SIGNATURE_SYNTAX = "signature-syntax";

    private static final Pattern HEAD =
            Pattern.compile("^(static\\s+)?(?:(.+?)\\s+)?([a-z][A-Za-z0-9]*)$");
    private static final Pattern PARAMETER = Pattern.compile("^(.+?)\\s+([a-z][A-Za-z0-9]*)$");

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
        Matcher head = HEAD.matcher(signature.substring(0, open).strip());
        if (!head.matches()) {
            throw syntax(
                    text, "expected [static] [ReturnType] name(...) with a camelCase method name");
        }
        Optional<ParsedType> returnType = returnType(head.group(2), text);
        List<MethodModel.Parameter> parameters =
                parameters(signature.substring(open + 1, signature.length() - 1), text);
        return new MethodModel(
                head.group(1) != null, returnType.map(ParsedType::type), head.group(3), parameters);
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
            Matcher parameter = PARAMETER.matcher(part.strip());
            if (!parameter.matches()) {
                throw syntax(signature, "parameter '" + part.strip() + "' should be 'Type name'");
            }
            String name = parameter.group(2);
            if (!names.add(name)) {
                throw syntax(signature, "parameter '" + name + "' is declared twice");
            }
            ParsedType type = types.parse(parameter.group(1));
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
                SIGNATURE_SYNTAX, "invalid signature '" + text.strip() + "': " + detail);
    }
}
