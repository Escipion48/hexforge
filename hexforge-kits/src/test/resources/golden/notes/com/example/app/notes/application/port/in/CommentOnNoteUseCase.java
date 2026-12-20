package com.example.app.notes.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.notes.application.port.in.command.CommentOnNoteCommand;
import com.example.app.notes.domain.NoteAccessDeniedException;

import java.util.UUID;

/**
 * Executes {@link CommentOnNoteCommand}.
 *
 * <p>Can fail with {@link NoteAccessDeniedException}.
 */
public interface CommentOnNoteUseCase extends UseCase<CommentOnNoteCommand, UUID> {}
