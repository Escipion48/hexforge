package com.example.app.users.domain;

import com.example.app.security.domain.AuthenticatedUser;

import org.jmolecules.ddd.annotation.Service;

import java.util.UUID;

@Service
public final class UserAccessPolicy {
    private UserAccessPolicy() {}

    public static void assertCanManage(AuthenticatedUser requester, UUID targetUserId) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
