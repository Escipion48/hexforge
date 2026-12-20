package com.example.app.users.domain;

import java.io.Serial;

/** Domain exception of the Users module. */
public class UserAccessDeniedException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    public UserAccessDeniedException(String message) {
        super(message);
    }
}
