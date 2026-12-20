package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.command.UpdateProductCommand;
import com.example.app.catalog.domain.ProductNotFoundException;
import com.example.app.common.UseCase;

/**
 * Executes {@link UpdateProductCommand}.
 *
 * <p>Can fail with {@link ProductNotFoundException}.
 */
public interface UpdateProductUseCase extends UseCase<UpdateProductCommand, Void> {}
