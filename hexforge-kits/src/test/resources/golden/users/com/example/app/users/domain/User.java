package com.example.app.users.domain;

import com.example.app.security.domain.Role;

import org.jmolecules.ddd.annotation.AggregateRoot;
import org.jmolecules.ddd.annotation.Identity;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@AggregateRoot
public class User {
    @Identity private final UUID id;
    private final Long version;
    private String username;
    private String password;
    private Set<Role> roles;
    private List<AlertSubscription> alertSubscriptions;

    private User(
            UUID id,
            Long version,
            String username,
            String password,
            Set<Role> roles,
            List<AlertSubscription> alertSubscriptions) {
        Objects.requireNonNull(id, "id should not be null");
        Objects.requireNonNull(username, "username should not be null");
        Objects.requireNonNull(password, "password should not be null");
        Objects.requireNonNull(roles, "roles should not be null");
        Objects.requireNonNull(alertSubscriptions, "alertSubscriptions should not be null");
        if (username.isBlank()) {
            throw new IllegalArgumentException("username should not be blank");
        }
        if (password.isBlank()) {
            throw new IllegalArgumentException("password should not be blank");
        }

        this.id = id;
        this.version = version;
        this.username = username;
        this.password = password;
        this.roles = new LinkedHashSet<>(roles);
        this.alertSubscriptions = new ArrayList<>(alertSubscriptions);
    }

    /** Creates a new User. */
    public static User create(
            String username,
            String password,
            Set<Role> roles,
            List<AlertSubscription> alertSubscriptions) {
        return new User(UUID.randomUUID(), null, username, password, roles, alertSubscriptions);
    }

    /** Rebuilds a User from storage. */
    public static User reconstitute(
            UUID id,
            Long version,
            String username,
            String password,
            Set<Role> roles,
            List<AlertSubscription> alertSubscriptions) {
        return new User(id, version, username, password, roles, alertSubscriptions);
    }

    public UUID getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Set<Role> getRoles() {
        return Set.copyOf(roles);
    }

    public List<AlertSubscription> getAlertSubscriptions() {
        return List.copyOf(alertSubscriptions);
    }

    public Long getVersion() {
        return version;
    }

    public void addAlertSubscription(AlertSubscription subscription) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public void deleteAlertSubscription(AlertSubscription subscription) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public void changeUsername(String newUsername) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }

    public void changePassword(String newPassword) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
