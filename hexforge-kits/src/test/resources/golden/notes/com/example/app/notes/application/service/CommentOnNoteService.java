package com.example.app.notes.application.service;

import com.example.app.notes.application.port.in.CommentOnNoteUseCase;
import com.example.app.notes.application.port.in.command.CommentOnNoteCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CommentOnNoteService implements CommentOnNoteUseCase {
    @CommandHandler
    @Override
    public UUID execute(CommentOnNoteCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
