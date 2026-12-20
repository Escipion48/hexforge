package io.github.escipion48.hexforge.dsl;

import java.util.Set;

/** Names the generated Java code cannot use. */
final class JavaNames {

    private static final Set<String> KEYWORDS =
            Set.of(
                    "abstract",
                    "assert",
                    "boolean",
                    "break",
                    "byte",
                    "case",
                    "catch",
                    "char",
                    "class",
                    "const",
                    "continue",
                    "default",
                    "do",
                    "double",
                    "else",
                    "enum",
                    "extends",
                    "final",
                    "finally",
                    "float",
                    "for",
                    "goto",
                    "if",
                    "implements",
                    "import",
                    "instanceof",
                    "int",
                    "interface",
                    "long",
                    "native",
                    "new",
                    "package",
                    "private",
                    "protected",
                    "public",
                    "return",
                    "short",
                    "static",
                    "strictfp",
                    "super",
                    "switch",
                    "synchronized",
                    "this",
                    "throw",
                    "throws",
                    "transient",
                    "try",
                    "void",
                    "volatile",
                    "while",
                    "true",
                    "false",
                    "null",
                    "var",
                    "yield",
                    "record",
                    "sealed",
                    "permits",
                    "when",
                    "_");

    /** Type names of the language or of {@code java.lang} that a declared type would shadow. */
    private static final Set<String> RESERVED_TYPES =
            Set.of(
                    "String",
                    "UUID",
                    "Instant",
                    "LocalDate",
                    "ZonedDateTime",
                    "BigDecimal",
                    "List",
                    "Set",
                    "Map",
                    "Optional",
                    "Pageable",
                    "PagedResponse",
                    "SliceResponse",
                    "UseCase",
                    "Object",
                    "Void",
                    "Integer",
                    "Long",
                    "Boolean",
                    "Class",
                    "Enum",
                    "Record",
                    "Exception",
                    "RuntimeException",
                    "Override",
                    "Deprecated");

    private JavaNames() {}

    static boolean isKeyword(String name) {
        return KEYWORDS.contains(name);
    }

    static boolean isReservedType(String name) {
        return RESERVED_TYPES.contains(name);
    }
}
