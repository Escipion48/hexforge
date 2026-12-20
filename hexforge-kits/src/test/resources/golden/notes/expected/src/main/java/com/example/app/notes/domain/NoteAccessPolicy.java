package com.example.app.notes.domain;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.ddd.annotation.Service;

@Service
public final class NoteAccessPolicy {
    private NoteAccessPolicy() {}

    public static void assertCanEdit(AuthenticatedUser requester, Note note) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
