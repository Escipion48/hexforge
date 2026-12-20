package com.example.app.users.application.service;

import com.example.app.users.application.port.in.GetUserByIdUseCase;
import com.example.app.users.application.port.in.query.GetUserByIdQuery;
import com.example.app.users.domain.UserDetails;

import org.springframework.stereotype.Service;

@Service
public class GetUserByIdService implements GetUserByIdUseCase {
    @Override
    public UserDetails execute(GetUserByIdQuery input) {
        throw new UnsupportedOperationException("hexforge: implement with TDD");
    }
}
