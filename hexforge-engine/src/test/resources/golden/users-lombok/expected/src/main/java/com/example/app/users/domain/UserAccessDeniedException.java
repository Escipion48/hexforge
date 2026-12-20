package com.example.app.users.domain;

/** Domain exception of the Users module. */
public class UserAccessDeniedException extends RuntimeException {

    public UserAccessDeniedException(String message) {
        super(message);
    }
}
