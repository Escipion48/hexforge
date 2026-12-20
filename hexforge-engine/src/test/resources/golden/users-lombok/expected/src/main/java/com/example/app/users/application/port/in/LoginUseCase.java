package com.example.app.users.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.security.domain.AccessToken;
import com.example.app.users.application.port.in.command.LoginCommand;
import com.example.app.users.domain.InvalidCredentialsException;

/**
 * Executes {@link LoginCommand}.
 *
 * <p>Can fail with {@link InvalidCredentialsException}.
 */
public interface LoginUseCase extends UseCase<LoginCommand, AccessToken> {}
