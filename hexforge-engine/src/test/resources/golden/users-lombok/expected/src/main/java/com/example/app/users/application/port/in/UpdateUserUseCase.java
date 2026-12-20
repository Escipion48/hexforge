package com.example.app.users.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.users.application.port.in.command.UpdateUserCommand;
import com.example.app.users.domain.UserAccessDeniedException;

/**
 * Executes {@link UpdateUserCommand}.
 *
 * <p>Can fail with {@link UserAccessDeniedException}.
 */
public interface UpdateUserUseCase extends UseCase<UpdateUserCommand, Void> {}
