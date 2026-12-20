package io.github.escipion48.hexforge.model;

import java.util.Locale;

/** Value of the {@code crud} key: which service body hexforge generates. */
public enum CrudOperation {
    CREATE,
    READ,
    UPDATE,
    DELETE,
    LIST,
    SLICE;

    /** Parses the lower-case keyword used in the language. */
    public static CrudOperation fromKeyword(String keyword) {
        return valueOf(keyword.toUpperCase(Locale.ROOT));
    }

    /** Whether the operation loads one aggregate by id and so can fail with not-found. */
    public boolean loadsById() {
        return this == READ || this == UPDATE || this == DELETE;
    }
}
