package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.command.DeleteProductCommand;
import com.example.app.catalog.domain.ProductNotFoundException;
import com.example.app.common.UseCase;

/**
 * Executes {@link DeleteProductCommand}.
 *
 * <p>Can fail with {@link ProductNotFoundException}.
 */
public interface DeleteProductUseCase extends UseCase<DeleteProductCommand, Void> {}
