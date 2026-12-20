package com.example.app.notes.domain;

import java.io.Serial;

/** Domain exception of the Notes module. */
public class NoteAccessDeniedException extends RuntimeException {

    @Serial private static final long serialVersionUID = 1L;

    public NoteAccessDeniedException(String message) {
        super(message);
    }
}
