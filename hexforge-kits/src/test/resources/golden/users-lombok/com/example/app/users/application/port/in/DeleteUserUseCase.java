package com.example.app.users.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.users.application.port.in.command.DeleteUserCommand;
import com.example.app.users.domain.UserAccessDeniedException;

/**
 * Executes {@link DeleteUserCommand}.
 *
 * <p>Can fail with {@link UserAccessDeniedException}.
 */
public interface DeleteUserUseCase extends UseCase<DeleteUserCommand, Void> {}
