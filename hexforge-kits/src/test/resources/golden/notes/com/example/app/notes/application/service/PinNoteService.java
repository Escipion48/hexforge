package com.example.app.notes.application.service;

import com.example.app.notes.application.port.in.PinNoteUseCase;
import com.example.app.notes.application.port.in.command.PinNoteCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class PinNoteService implements PinNoteUseCase {
    @CommandHandler
    @Override
    public Void execute(PinNoteCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
