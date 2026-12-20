package io.github.escipion48.hexforge.model;

import java.util.Arrays;
import java.util.Optional;

/** Scalar types of the module language. */
public enum ScalarType {
    STRING("String", "java.lang.String", "String"),
    UUID("UUID", "java.util.UUID", "UUID"),
    INT("int", "int", "Integer"),
    LONG("long", "long", "Long"),
    BOOLEAN("boolean", "boolean", "Boolean"),
    INSTANT("Instant", "java.time.Instant", "Instant"),
    LOCAL_DATE("LocalDate", "java.time.LocalDate", "LocalDate"),
    ZONED_DATE_TIME("ZonedDateTime", "java.time.ZonedDateTime", "ZonedDateTime"),
    BIG_DECIMAL("BigDecimal", "java.math.BigDecimal", "BigDecimal");

    private final String keyword;
    private final String qualifiedName;
    private final String boxedName;

    ScalarType(String keyword, String qualifiedName, String boxedName) {
        this.keyword = keyword;
        this.qualifiedName = qualifiedName;
        this.boxedName = boxedName;
    }

    /** Finds the scalar written as {@code keyword} in the language, case-sensitive. */
    public static Optional<ScalarType> fromKeyword(String keyword) {
        return Arrays.stream(values()).filter(s -> s.keyword.equals(keyword)).findFirst();
    }

    public String keyword() {
        return keyword;
    }

    public String javaName() {
        return keyword;
    }

    public String qualifiedName() {
        return qualifiedName;
    }

    public String boxedName() {
        return boxedName;
    }

    public boolean isPrimitive() {
        return this == INT || this == LONG || this == BOOLEAN;
    }

    public boolean isNumeric() {
        return this == INT || this == LONG || this == BIG_DECIMAL;
    }
}
