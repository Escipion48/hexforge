package com.example.app.users.application.port.in.command;

import com.example.app.security.domain.AuthenticatedUser;
import com.example.app.users.domain.AlertSubscription;

import org.jmolecules.architecture.cqrs.Command;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Command
public record UpdateUserCommand(
        AuthenticatedUser requester,
        UUID id,
        String username,
        String password,
        List<AlertSubscription> alertSubscriptionListToAdd,
        List<AlertSubscription> alertSubscriptionListToDelete) {
    public UpdateUserCommand {
        Objects.requireNonNull(requester, "requester should not be null");
        Objects.requireNonNull(id, "id should not be null");

        alertSubscriptionListToAdd =
                alertSubscriptionListToAdd == null ? null : List.copyOf(alertSubscriptionListToAdd);
        alertSubscriptionListToDelete =
                alertSubscriptionListToDelete == null
                        ? null
                        : List.copyOf(alertSubscriptionListToDelete);
    }

    @Override
    public String toString() {
        return "UpdateUserCommand[requester="
                + requester
                + ", id="
                + id
                + ", username="
                + username
                + ", password="
                + (password == null ? null : "****")
                + ", alertSubscriptionListToAdd="
                + alertSubscriptionListToAdd
                + ", alertSubscriptionListToDelete="
                + alertSubscriptionListToDelete
                + "]";
    }
}
