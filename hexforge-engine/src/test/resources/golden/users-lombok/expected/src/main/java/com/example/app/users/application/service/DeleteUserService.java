package com.example.app.users.application.service;

import com.example.app.users.application.port.in.DeleteUserUseCase;
import com.example.app.users.application.port.in.command.DeleteUserCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class DeleteUserService implements DeleteUserUseCase {
    @CommandHandler
    @Override
    public Void execute(DeleteUserCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
