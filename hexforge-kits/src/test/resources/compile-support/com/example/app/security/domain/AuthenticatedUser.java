package com.example.app.security.domain;

import java.util.Set;
import java.util.UUID;

public record AuthenticatedUser(UUID id, Set<Role> roles) {}
