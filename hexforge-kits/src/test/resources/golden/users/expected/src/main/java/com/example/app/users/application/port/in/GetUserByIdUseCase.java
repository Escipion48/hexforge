package com.example.app.users.application.port.in;

import com.example.app.common.UseCase;
import com.example.app.users.application.port.in.query.GetUserByIdQuery;
import com.example.app.users.domain.UserAccessDeniedException;
import com.example.app.users.domain.UserDetails;

/**
 * Executes {@link GetUserByIdQuery}.
 *
 * <p>Can fail with {@link UserAccessDeniedException}.
 */
public interface GetUserByIdUseCase extends UseCase<GetUserByIdQuery, UserDetails> {}
