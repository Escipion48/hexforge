package com.example.app.notes.application.service;

import com.example.app.notes.application.port.in.WriteNoteUseCase;
import com.example.app.notes.application.port.in.command.WriteNoteCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class WriteNoteService implements WriteNoteUseCase {
    @CommandHandler
    @Override
    public UUID execute(WriteNoteCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
