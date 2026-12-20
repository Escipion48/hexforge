package com.example.app.notes.domain;

/** Domain exception of the Notes module. */
public class NoteAccessDeniedException extends RuntimeException {

    public NoteAccessDeniedException(String message) {
        super(message);
    }
}
