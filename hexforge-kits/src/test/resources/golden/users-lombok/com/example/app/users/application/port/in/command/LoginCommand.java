package com.example.app.users.application.port.in.command;

import org.jmolecules.architecture.cqrs.Command;

import java.util.Objects;

@Command
public record LoginCommand(String username, String password) {
    public LoginCommand {
        Objects.requireNonNull(username, "username should not be null");
        Objects.requireNonNull(password, "password should not be null");
        if (username.isBlank()) {
            throw new IllegalArgumentException("username should not be blank");
        }
        if (password.isBlank()) {
            throw new IllegalArgumentException("password should not be blank");
        }
    }

    @Override
    public String toString() {
        return "LoginCommand[username=" + username + ", password=****]";
    }
}
