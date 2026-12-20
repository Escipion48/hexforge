package com.example.app.users.application.service;

import com.example.app.users.application.port.in.CreateUserUseCase;
import com.example.app.users.application.port.in.command.CreateUserCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class CreateUserService implements CreateUserUseCase {
    @CommandHandler
    @Override
    public UUID execute(CreateUserCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
