package com.example.app.users.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.users.application.port.in.command.CreateUserCommand;

import java.util.UUID;

/** Executes {@link CreateUserCommand}. */
public interface CreateUserUseCase extends UseCase<CreateUserCommand, UUID> {}
