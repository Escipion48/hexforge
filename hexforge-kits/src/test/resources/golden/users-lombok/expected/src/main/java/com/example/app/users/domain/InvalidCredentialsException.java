package com.example.app.users.domain;

import java.io.Serial;

/** Domain exception of the Users module. */
public class InvalidCredentialsException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
