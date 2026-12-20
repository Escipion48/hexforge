package com.example.app.catalog.application.port.in;

import com.example.app.catalog.application.port.in.command.CreateProductCommand;
import com.example.app.common.UseCase;

import java.util.UUID;

/** Executes {@link CreateProductCommand}. */
public interface CreateProductUseCase extends UseCase<CreateProductCommand, UUID> {}
