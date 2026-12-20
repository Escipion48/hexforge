package com.example.app.users.domain;

/** Domain exception of the Users module. */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException(String message) {
        super(message);
    }
}
