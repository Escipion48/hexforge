package com.example.app.users.application.port.out;

import com.example.app.common.EntityPort;
import com.example.app.users.domain.User;

import org.jmolecules.architecture.hexagonal.SecondaryPort;

import java.util.Optional;
import java.util.UUID;

@SecondaryPort
public interface UserPort extends EntityPort<User, UUID> {
    Optional<User> findByUsername(String username);
}
