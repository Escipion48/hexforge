package com.example.app.users.application.service;

import com.example.app.security.domain.AccessToken;
import com.example.app.users.application.port.in.LoginUseCase;
import com.example.app.users.application.port.in.command.LoginCommand;

import org.jmolecules.architecture.cqrs.CommandHandler;
import org.springframework.stereotype.Service;

@Service
public class LoginService implements LoginUseCase {
    @CommandHandler
    @Override
    public AccessToken execute(LoginCommand input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
