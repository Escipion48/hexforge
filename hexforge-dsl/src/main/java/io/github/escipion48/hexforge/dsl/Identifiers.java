package io.github.escipion48.hexforge.dsl;

import java.util.Optional;

/**
 * Checks of Java names in linear time, without regular expressions (they can backtrack or overflow
 * the stack on long input).
 */
final class Identifiers {

    /** Text before a trailing member name, and that name: {@code "static void check"}. */
    record Trailing(String before, String name) {}

    private Identifiers() {}

    /** {@code [A-Za-z_][A-Za-z0-9_]*}. */
    static boolean isIdentifier(String text) {
        if (text.isEmpty() || !isAsciiLetter(text.charAt(0)) && text.charAt(0) != '_') {
            return false;
        }
        return text.chars().allMatch(c -> isAsciiLetter(c) || isAsciiDigit(c) || c == '_');
    }

    /** camelCase member name: {@code [a-z][A-Za-z0-9]*}. */
    static boolean isMemberName(String text) {
        if (text.isEmpty() || text.charAt(0) < 'a' || text.charAt(0) > 'z') {
            return false;
        }
        return text.chars().allMatch(c -> isAsciiLetter(c) || isAsciiDigit(c));
    }

    /**
     * Fully qualified class name: lower-case first segment, any middle segments, PascalCase last
     * segment, e.g. {@code com.example.security.AuthenticatedUser}.
     */
    static boolean isQualifiedType(String text) {
        String[] segments = text.split("\\.", -1);
        if (segments.length < 2) {
            return false;
        }
        for (String segment : segments) {
            if (!isIdentifier(segment)) {
                return false;
            }
        }
        char first = segments[0].charAt(0);
        char last = segments[segments.length - 1].charAt(0);
        return (first == '_' || first >= 'a' && first <= 'z') && last >= 'A' && last <= 'Z';
    }

    /**
     * Splits {@code text} into what precedes its trailing member name and that name. The name must
     * be preceded by whitespace or start the text.
     */
    static Optional<Trailing> trailingMemberName(String text) {
        int start = text.length();
        while (start > 0 && Character.isLetterOrDigit(text.charAt(start - 1))) {
            start--;
        }
        String name = text.substring(start);
        String before = text.substring(0, start);
        boolean separated =
                before.isEmpty() || Character.isWhitespace(before.charAt(before.length() - 1));
        if (!isMemberName(name) || !separated) {
            return Optional.empty();
        }
        return Optional.of(new Trailing(before.strip(), name));
    }

    private static boolean isAsciiLetter(int c) {
        return c >= 'a' && c <= 'z' || c >= 'A' && c <= 'Z';
    }

    private static boolean isAsciiDigit(int c) {
        return c >= '0' && c <= '9';
    }
}
