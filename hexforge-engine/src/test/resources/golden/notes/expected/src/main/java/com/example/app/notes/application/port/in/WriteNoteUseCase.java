package com.example.app.notes.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.notes.application.port.in.command.WriteNoteCommand;

import java.util.UUID;

/** Executes {@link WriteNoteCommand}. */
public interface WriteNoteUseCase extends UseCase<WriteNoteCommand, UUID> {}
