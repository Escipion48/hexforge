package com.example.app.notes.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.notes.application.port.in.command.PinNoteCommand;
import com.example.app.notes.domain.NoteAccessDeniedException;

/**
 * Executes {@link PinNoteCommand}.
 *
 * <p>Can fail with {@link NoteAccessDeniedException}.
 */
public interface PinNoteUseCase extends UseCase<PinNoteCommand, Void> {}
