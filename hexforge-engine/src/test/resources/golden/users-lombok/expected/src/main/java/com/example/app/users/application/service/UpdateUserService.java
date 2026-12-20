package com.example.app.users.application.service;

import com.example.app.users.application.port.in.UpdateUserUseCase;
import com.example.app.users.application.port.in.command.UpdateUserCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class UpdateUserService implements UpdateUserUseCase {
    @CommandHandler
    @Override
    public Void execute(UpdateUserCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
