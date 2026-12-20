package io.github.escipion48.hexforge.dsl;

import java.io.Serial;

/** A problem in a type expression or signature, reported as a diagnostic with {@link #code()}. */
final class InvalidSpecException extends Exception {

    @Serial private static final long serialVersionUID = 1L;

    private final String code;

    InvalidSpecException(String code, String message) {
        super(message);
        this.code = code;
    }

    String code() {
        return code;
    }
}
